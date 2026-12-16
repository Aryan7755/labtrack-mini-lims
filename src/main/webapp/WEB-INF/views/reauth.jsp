<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="row justify-content-center"><div class="col-md-5">
<div class="card shadow-sm"><div class="card-body">
  <h4>Confirm your identity</h4>
  <p class="text-muted">Approving <strong><c:out value="${sample.sampleCode}"/></strong> requires your password. The confirmation is valid for 2 minutes.</p>
  <c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>
  <form method="post" action="${ctx}/app/reauth">
    <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
    <input type="hidden" name="id" value="${sample.id}">
    <div class="mb-3"><label class="form-label">Password</label>
      <input name="password" type="password" class="form-control" required autofocus></div>
    <button class="btn btn-primary">Confirm</button>
    <a class="btn btn-link" href="${ctx}/app/samples/view?id=${sample.id}">Cancel</a>
  </form>
</div></div></div></div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
