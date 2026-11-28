export default (initialState: {
  currentUser?: API.CurrentUser;
}|undefined) => {
    const currentUser = initialState?.currentUser;
    return {
      canAdmin: currentUser?.userRole===1,
    };
};