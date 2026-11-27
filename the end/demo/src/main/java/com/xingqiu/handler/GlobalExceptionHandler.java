package com.xingqiu.handler;

import com.xingqiu.common.BaseResponse;
import com.xingqiu.common.ResultUtils;
import com.xingqiu.pojo.domain.Exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器
 *
 * 之前的问题：业务代码里 throw new BusinessException(...) 抛出来没人接，
 * Spring 把「不认识的异常」一律当成服务器故障，返回 HTTP 500 —— 状态码没有语义，
 * 而且默认的 /error 处理还会把 Java 堆栈（类名、行号、框架版本）一起返回给前端。
 *
 * 现在：异常都先经过这里翻译一遍，响应体统一成和成功时一样的 BaseResponse（code / msg / data），
 * 前端只认一种结构，不用再判断「这次有没有 data」。
 *   - BusinessException → 按 ErrorCode 换成 400/401/403
 *   - 其它没预料到的异常 → 500，但堆栈只写在服务端日志里，对外只说「服务器开小差了」
 */
@Slf4j
@RestControllerAdvice // = ControllerAdvice:全局拦截所有Controller抛出的异常
                    // +ResponseBody:给前端的返回值转JSON
public class GlobalExceptionHandler {

    /**
     * 自己人：业务代码主动抛的异常，ErrorCode 就是为这里准备的
     */
    @ExceptionHandler(BusinessException.class)//@ExceptionHandler(X.class)表示该异常处理器处理X类型的异常
    public ResponseEntity<BaseResponse<Void>> handleBusinessException(
            BusinessException e, HttpServletRequest request) {
        HttpStatus status = toHttpStatus(e.getCode());
        // 业务异常是预期内的（未登录、参数错都很正常），用 warn 就够，别去刷 error 日志
        log.warn("业务异常 {} {} → HTTP {} code={} msg={}",
                request.getMethod(), request.getRequestURI(),
                status.value(), e.getCode(), e.getMessage());
        return buildResponse(status, e.getCode(), e.getMessage());
    }

    /**
     * 访问了不存在的接口（比如前端调了模板里的假地址）
     *
     * 不拦的话会被下面的 Exception 兜底成 500，看起来像后端崩了，实际只是路径写错
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<BaseResponse<Void>> handleNotFound(
            NoResourceFoundException e, HttpServletRequest request) {
        log.warn("接口不存在 {} {}", request.getMethod(), request.getRequestURI());
        return buildResponse(HttpStatus.NOT_FOUND, 40400, "接口不存在");
    }

    /**
     * 请求体读不出来：前端发的 JSON 格式不对，或者该带 body 的接口没带 body
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<BaseResponse<Void>> handleNotReadable(
            HttpMessageNotReadableException e, HttpServletRequest request) {
        log.warn("请求体解析失败 {} {}", request.getMethod(), request.getRequestURI());
        return buildResponse(HttpStatus.BAD_REQUEST, 40000, "请求体格式不正确");
    }

    /**
     * 兜底：空指针、数据库连不上这类没预料到的异常
     *
     * 关键在 log.error 的最后一个参数 e —— 堆栈会写进服务端日志（你在控制台能看到），
     * 但响应体里只有一句人话，前端拿不到任何类名行号
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse<Void>> handleException(
            Exception e, HttpServletRequest request) {
        log.error("未预期异常 {} {}", request.getMethod(), request.getRequestURI(), e);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, 50000, "服务器开小差了，请稍后重试");
    }

    private ResponseEntity<BaseResponse<Void>> buildResponse(HttpStatus status, int code, String message) {
        // 字段名是 msg（不是 message），和成功响应保持同一套结构
        return ResponseEntity.status(status)
                .body(ResultUtils.error(code, message == null ? "请求失败" : message));
    }

    /**
     * ErrorCode 的取值规律正好是「HTTP 状态码 × 100」：40000→400、40100→401、40300→403
     * 没登记过的值一律按 500 处理，宁可说「服务器出错」也不要瞎猜一个状态码
     */
    private HttpStatus toHttpStatus(int code) {//把业务 code，翻译成 HTTP 状态码
        return switch (code / 100) {
            case 400 -> HttpStatus.BAD_REQUEST;
            case 401 -> HttpStatus.UNAUTHORIZED;
            case 403 -> HttpStatus.FORBIDDEN;
            case 404 -> HttpStatus.NOT_FOUND;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
