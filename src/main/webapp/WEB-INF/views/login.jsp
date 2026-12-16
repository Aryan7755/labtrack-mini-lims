<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="row justify-content-center"><div class="col-md-4">
<div class="card shadow-sm"><div class="card-body">
  <h4 class="mb-3">Sign in</h4>
  <c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>
  <form method="post" action="${ctx}/login">
    <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
    <div class="mb-3"><label class="form-label">Username</label>
      <input name="username" class="form-control" required autofocus></div>
    <div class="mb-3"><label class="form-label">Password</label>
      <input name="password" type="password" class="form-control" required></div>
    <button class="btn btn-primary w-100">Login</button>
  </form>
</div></div></div></div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
