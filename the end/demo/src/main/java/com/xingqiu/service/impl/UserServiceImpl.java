package com.xingqiu.service.impl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xingqiu.pojo.domain.Exception.BusinessException;
import com.xingqiu.pojo.domain.Exception.ErrorCode;
import com.xingqiu.pojo.domain.Request.UserUpdatePasswordRequest;
import com.xingqiu.pojo.domain.Request.UserUpdateRequest;
import com.xingqiu.pojo.domain.UserDTO;
import com.xingqiu.pojo.domain.User;
import com.xingqiu.pojo.domain.UserQuery;
import com.xingqiu.service.UserService;
import com.xingqiu.mapper.UserMapper;
import com.xingqiu.utils.PasswordUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.xingqiu.constant.UserConstant.USER_LOGIN_STATE;
import static com.xingqiu.pojo.domain.Exception.ErrorCode.NOT_LOGIN_ERROR;

/**
 * 用户注册实现类
 *
 * @author Lenovo
 * @description 针对表【user(用户表)】的数据库操作Service实现
 * @createDate 2026-09-20 20:02:39
 */
@Service
@Slf4j
//Mybatis-plus封装的service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    /** 邮箱：允许字母数字和 . _ % + -，域名至少带一个点 */
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.%+-]+@[\\w-]+(\\.[\\w-]+)+$");

    /** 手机号：中国大陆 11 位 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    /** 头像大小上限 2MB */
    private static final long MAX_AVATAR_SIZE = 2 * 1024 * 1024;

    /** 头像保存目录，dev / prod 各自在 yml 里配 */
    @Value("${app.upload.avatar-dir:./uploads/avatar}")
    private String avatarDir;

    /** 项目 context-path（/api），拼头像可访问地址时要用 */
    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword,String planetCode) {
        //1.校验
        if (StringUtils.isAnyBlank(userAccount,userPassword,checkPassword,planetCode)) {
            log.info("请填写好全部信息");
            return -1;
        }
        //校验账户
        if (userAccount.length() < 4) {
            log.info("账号长度不得小于4");
            return -1;
        };
        if (checkPassword.length() < 8 || userPassword.length() < 8) {
            log.info("密码长度不得小于8");
            return -1;
        }
        if(planetCode.length()>5){
            return -1;
        }

        //账号不能包含特殊字符
        String validPattern = "\\pP|\\pS|\\s+";//Java 字符串里 \\ 是一个反斜杠，所以真正的正则是：\pP | \pS | \s+，账号里只要有标点、符号、空白，就算非法。
        Matcher matcher = Pattern.compile(validPattern)//把正则编译成一个模式
                            .matcher(userAccount);//拿着这个模式去检查账号
        if (matcher.find()) {//找到一个匹配就返回ture
            log.info("账号不能包含特殊字符");
            return -1;
        }
        //校验密码和校验密码是否相同
        if (!userPassword.equals(checkPassword)) {
            log.info("密码与校验码不匹配");
            return -1;
        }
        //账号不能重复（先查一次给用户友好提示；真正的并发安全靠数据库唯一索引）
        QueryWrapper<User> accountWrapper = new QueryWrapper<>();
        accountWrapper.eq("user_account", userAccount);//这里的“user_account"是数据库字段
        if (baseMapper.selectCount(accountWrapper) > 0) {//这里的baseMapper是ServiceImpl的父类CrudRespository的成员变量
            log.info("账号重复");
            return -1;
        }
        //星球编号不能重复
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("planet_code", planetCode);
        long count = baseMapper.selectCount(queryWrapper);
        if (count > 0) {
            log.info("星球编号重复");
            return -1;
        }

        //2.加密（BCrypt，自带随机盐）
        String handledPassword = PasswordUtils.encode(userPassword);
        //3.插入数据
        User user = new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(handledPassword);//数据库中一定不能存原始密码
        user.setPlanetCode(planetCode);       // ← 别漏，否则库里 planet_code 永远是 NULL
        int result;
        try {
            result = baseMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 两个请求同时通过了上面的查重，由数据库唯一索引兜底
            log.info("账号或星球编号重复（并发注册）");
            return -1;
        }
        if (result <= 0) {
            return -1;
        }
        Long id = user.getId();
        if (id == null) {
            return -1;
        }
        log.info("注册成功");
        return user.getId();
    }

    @Override
    public User userLogin(String userAccount, String userPassword, HttpServletRequest request) {
        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            log.info("请填写好全部信息");
            return null;
        }
        //1.校验账户
        if (userAccount.length() < 4) {
            log.info("账号长度不得小于4");
            return null;
        }
        if (userPassword.length() < 8) {
            log.info("密码长度不得小于8");
            return null;
        }
        //账号不能包含特殊字符
        String validPattern = "\\pP|\\pS|\\s+";
        Matcher matcher = Pattern.compile(validPattern).matcher(userAccount);
        if (matcher.find()) {
            log.info("账号不能包含特殊字符");
            return null;
        }
        //2.先按账号查人，再在 Java 里比密码
        //（BCrypt 每次加密结果都不同，没法像 MD5 那样把密文拼进 SQL 条件）
        QueryWrapper<User> queryWrapper = new QueryWrapper<User>();
        queryWrapper.eq("user_account", userAccount);
        User user = baseMapper.selectOne(queryWrapper);
        if (user == null || !PasswordUtils.matches(userPassword, user.getUserPassword())) {
            log.info("账号或密码错误，登录失败");
            return null;
        }
        // 老用户还是 MD5 密文，登录成功后顺手升级成 BCrypt
        if (!PasswordUtils.isBcrypt(user.getUserPassword())) {
            User upgrade = new User();
            upgrade.setId(user.getId());
            upgrade.setUserPassword(PasswordUtils.encode(userPassword));
            this.updateById(upgrade);
            log.info("密码已从 MD5 升级为 BCrypt，userId={}", user.getId());
        }
        //3.用户脱敏，就是构造一个新的user，只把能返回给前端的返回
        User safetyUser = getsafetyUser(user);
        //4.记录用户的登录态：只存 id，角色/状态每次请求现查，避免管理员被降权后旧会话仍然有效
        request.getSession().setAttribute(USER_LOGIN_STATE, user.getId());
        log.info("登录成功，欢迎回来");
        return safetyUser;
    }

    @Override
    public List<UserDTO> find(String userAccount) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        // 条件为空时 like 会被跳过，等于查全部；所以空串时直接按无条件查
        queryWrapper.like(StringUtils.isNotBlank(userAccount), "user_account", userAccount);
        //like方法的第一参数用来控制是否将值拼进SQL
        List<User> userList = baseMapper.selectList(queryWrapper);
        log.info("查询成功");
        // 统一转 DTO，避免把密码、逻辑删除标记等字段带到前端
        return userList.stream().map(this::toDTO).toList();
    }

    /**
     * 实体转 DTO：只保留允许给前端看的字段
     */
    private UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUserName(user.getUserName());
        dto.setUserAccount(user.getUserAccount());
        dto.setPlanetCode(user.getPlanetCode());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setGender(user.getGender());
        dto.setPhone(user.getPhone());
        dto.setEmail(user.getEmail());
        dto.setUserStatus(user.getUserStatus());
        dto.setUserRole(user.getUserRole());
        dto.setCreatTime(user.getCreatTime());
        dto.setUpdateTime(user.getUpdateTime());
        return dto;
    }
    @Override
    public User getsafetyUser(User originUser){
        User safetyUser = new User();
        safetyUser.setId(originUser.getId());
        safetyUser.setUserName(originUser.getUserName());
        safetyUser.setUserAccount(originUser.getUserAccount());
        safetyUser.setAvatarUrl(originUser.getAvatarUrl());
        safetyUser.setGender(originUser.getGender());
        safetyUser.setPhone(originUser.getPhone());
        safetyUser.setEmail(originUser.getEmail());
        safetyUser.setPlanetCode(originUser.getPlanetCode());
        safetyUser.setUserRole(originUser.getUserRole());
        safetyUser.setUserStatus(originUser.getUserStatus());
        safetyUser.setCreatTime(originUser.getCreatTime());
        safetyUser.setUpdateTime(originUser.getUpdateTime());
        return safetyUser;
    }


    /**
     * **管理员分页查询用户的 Service 业务方法**：接收分页对象 + 查询条件，按条件分页查数据库用户，自动过滤掉密码等敏感字段，返回脱敏后的 UserDTO 分页数据
     * @param page 分页对象
     * @param query 查询条件
     * @return
     */
    @Override
    public IPage<UserDTO> getUserPage(Page<User> page, UserQuery query) {
        // 构建查询条件
        //var wrapper = Wrappers.lambdaQuery(User.class);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        // 逻辑删除：只查未删除
        wrapper.eq(User::getIsDelete, 0);//User:getIsDelete等价于Lambda表达式user->user.getIsDelete(),先拿到User类的getIsDelete()这个方法，底层MP通过反射拿到这个方法对应的实体属性，再映射到数据库字段"is_delete"

        // 动态拼接条件，前端参数不为空才生效
        if(StringUtils.isNotBlank(query.getUserAccount())){//user_account是String类型，存在空串"",空格“ ”以及null，所以要用isNotBlank(),如果用！=null,前端传来一个空串，会模糊匹配所有账户
            wrapper.like(User::getUserAccount, query.getUserAccount());
        }
        if(StringUtils.isNotBlank(query.getUserName())){
            wrapper.like(User::getUserName, query.getUserName());
        }
        if(StringUtils.isNotBlank(query.getPlanetCode())){
            wrapper.like(User::getPlanetCode, query.getPlanetCode());
        }
        if(query.getUserRole() != null){//user_role是Integer类型，只有null一种情况
            wrapper.eq(User::getUserRole, query.getUserRole());
        }
        if(query.getUserStatus() != null){
            wrapper.eq(User::getUserStatus, query.getUserStatus());
        }
        // 创建时间倒序，最新的在最上面
          wrapper.orderByDesc(User::getCreatTime);
        //(升序orderByAsc，时间早的排在前)
        IPage<User> userPage = baseMapper.selectPage(page, wrapper);//selectPage方法返回Page(IPage的实现类，面向接口编程)

        // 实体转DTO，过滤密码
        return userPage.convert(this::toDTO);
    }

    @Override
    public boolean updatePassword(UserUpdatePasswordRequest req, User loginUser) {
        if(loginUser == null){
            log.info("用户不存在");
            return false;
        }
        String oldPassword = req.getOldPassword();
        String newPassword = req.getNewPassword();
        String checkPassword = req.getCheckPassword();
        // 1. 非空校验
        if (StringUtils.isAnyBlank(oldPassword, newPassword, checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        //2.长度校验
        if(newPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"密码长度不足");
        }
        //3.两次输入一致
        if(!newPassword.equals(checkPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"两次输入的密码不一致");
        }
        // 4. 新密码不能和原密码相同，否则等于没改
        if (newPassword.equals(oldPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "新密码不能与原密码相同");
        }
        // 5. 校验原密码（自动兼容老的 MD5 密文）
        User dbUser = this.getById(loginUser.getId());
        // 理论上 getLoginUser 已经查过一次，这里防的是查出来之后又被删掉
        if (dbUser == null) {
            throw new BusinessException(NOT_LOGIN_ERROR, "用户不存在，请重新登录");
        }
        if (!PasswordUtils.matches(oldPassword, dbUser.getUserPassword())) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "原密码错误");
        }
        //6.更新密码（BCrypt 加密）
        User updateUser = new User();
        updateUser.setId(loginUser.getId());
        updateUser.setUserPassword(PasswordUtils.encode(newPassword));
        return this.updateById(updateUser);
    }

    @Override
    public boolean updateUserInfo(UserUpdateRequest req, User loginUser) {
        if (loginUser == null) {
            throw new BusinessException(NOT_LOGIN_ERROR, "未登录，请先登录");
        }
        if (req == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        // 用请求体里的字段拼一个只含 id 的更新对象：
        // 账号、密码、角色、状态一律不接受客户端传值
        User updateUser = new User();
        updateUser.setId(loginUser.getId());
        boolean touched = false;

        if (req.getUserName() != null) {
            String userName = req.getUserName().trim();
            if (userName.length() > 30) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "昵称不能超过 30 个字符");
            }
            updateUser.setUserName(userName);
            touched = true;
        }
        if (req.getEmail() != null) {
            String email = req.getEmail().trim();
            // 允许传空串 = 解绑邮箱
            if (StringUtils.isNotBlank(email) && !EMAIL_PATTERN.matcher(email).matches()) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "邮箱格式不正确");
            }
            if (email.length() > 100) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "邮箱长度不能超过 100 个字符");
            }
            updateUser.setEmail(email);
            touched = true;
        }
        if (req.getPhone() != null) {
            String phone = req.getPhone().trim();
            if (StringUtils.isNotBlank(phone) && !PHONE_PATTERN.matcher(phone).matches()) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "手机号格式不正确");
            }
            updateUser.setPhone(phone);
            touched = true;
        }
        if (req.getGender() != null) {
            if (req.getGender() != 0 && req.getGender() != 1) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "性别取值不合法");
            }
            updateUser.setGender(req.getGender());
            touched = true;
        }
        if (req.getAvatarUrl() != null) {
            String avatarUrl = req.getAvatarUrl().trim();
            if (avatarUrl.length() > 512) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "头像地址过长");
            }
            updateUser.setAvatarUrl(avatarUrl);
            touched = true;
        }

        if (!touched) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "没有要更新的内容");
        }
        return this.updateById(updateUser);
    }

    @Override
    public User updateAvatar(MultipartFile file, User loginUser) {
        if (loginUser == null) {
            throw new BusinessException(NOT_LOGIN_ERROR, "未登录，请先登录");
        }
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "请选择要上传的图片");
        }
        if (file.getSize() > MAX_AVATAR_SIZE) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "头像不能超过 2MB");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "读取上传文件失败");
        }
        // 不信任客户端给的文件名和 Content-Type，按文件头判断真实类型
        String ext = detectImageExtension(bytes);
        if (ext == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "只支持 JPG/PNG/GIF/WEBP 格式的图片");
        }

        Path dir = Paths.get(avatarDir).toAbsolutePath().normalize();
        // 文件名自己生成：用户 id + 随机串，客户端传什么都进不了路径
        String fileName = loginUser.getId() + "_" + UUID.randomUUID().toString().replace("-", "") + ext;
        Path target = dir.resolve(fileName).normalize();
        if (!target.startsWith(dir)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "文件名不合法");
        }
        try {
            Files.createDirectories(dir);
            Files.write(target, bytes);
        } catch (IOException e) {
            log.error("头像写入磁盘失败 {}", target, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "头像保存失败");
        }

        // 换了新头像就把旧文件删掉；只删本目录内的，外链头像不动
        String urlPrefix = contextPath + "/upload/avatar/";
        User dbUser = this.getById(loginUser.getId());
        String oldAvatar = dbUser == null ? null : dbUser.getAvatarUrl();
        if (StringUtils.isNotBlank(oldAvatar) && oldAvatar.startsWith(urlPrefix)) {
            Path oldPath = dir.resolve(oldAvatar.substring(urlPrefix.length())).normalize();
            if (oldPath.startsWith(dir) && !oldPath.equals(target)) {
                try {
                    Files.deleteIfExists(oldPath);
                } catch (IOException e) {
                    // 删不掉不影响本次上传，记一条日志就行
                    log.warn("旧头像删除失败 {}", oldPath);
                }
            }
        }

        User updateUser = new User();
        updateUser.setId(loginUser.getId());
        updateUser.setAvatarUrl(urlPrefix + fileName);
        if (!this.updateById(updateUser)) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "头像更新失败");
        }
        log.info("用户 {} 更新头像 {}", loginUser.getId(), updateUser.getAvatarUrl());
        return getsafetyUser(this.getById(loginUser.getId()));
    }

    /**
     * 读文件头判断图片格式，认不出来返回 null
     */
    private String detectImageExtension(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return ".png";
        }
        if (b.length >= 6 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') {
            return ".gif";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return ".webp";
        }
        return null;
    }

    @Override
    public User getLoginUser(HttpServletRequest request) {
        // 1. 从 session 拿到登录用户 id
        HttpSession session = request.getSession(false);
        if(session == null) {
            throw new BusinessException(NOT_LOGIN_ERROR,"未登录，请先登录");
        }
        Object loginState = session.getAttribute(USER_LOGIN_STATE);
        if (!(loginState instanceof Long userId)) {
            throw new BusinessException(NOT_LOGIN_ERROR, "未登录，请先登录");
        }
        // 2. 每次请求查库，保证拿到的是最新的角色和状态（降权、封禁立即生效）
        User loginUser = this.getById(userId);
        if (loginUser == null) {
            throw new BusinessException(NOT_LOGIN_ERROR, "用户不存在，请重新登录");
        }
        if (loginUser.getUserStatus() == null || loginUser.getUserStatus() != 0) {
            throw new BusinessException(ErrorCode.FORBIDDEN_ERROR, "账号已被封禁");
        }
        return loginUser;
    }

    @Override
    public int userLogout(HttpServletRequest request) {
        // 直接销毁会话，而不是只删一个属性：旧 JSESSIONID 上的其他东西也一并作废
        request.getSession().invalidate();
        return 1;
    }
}




