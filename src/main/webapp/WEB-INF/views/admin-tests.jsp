<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h3 class="m-0">Test definitions</h3>
  <a class="btn btn-outline-secondary btn-sm" href="${ctx}/app/admin/specs">Specifications</a>
</div>
<c:if test="${not empty flashOk}"><div class="alert alert-success"><c:out value="${flashOk}"/></div></c:if>
<c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>
<form method="post" action="${ctx}/app/admin/tests" class="card card-body shadow-sm mb-4">
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <input type="hidden" name="id" value="<c:out value='${fId}'/>">
  <div class="row g-2">
    <div class="col-md-4"><label class="form-label">Name</label>
      <input name="name" class="form-control" maxlength="100" required value="<c:out value='${fName}'/>"></div>
    <div class="col-md-2"><label class="form-label">Unit</label>
      <input name="unit" class="form-control" maxlength="20" required value="<c:out value='${fUnit}'/>"></div>
    <div class="col-md-4"><label class="form-label">Method</label>
      <input name="method" class="form-control" maxlength="100" value="<c:out value='${fMethod}'/>"></div>
    <div class="col-md-2 d-flex align-items-end"><button class="btn btn-primary w-100">${empty fId ? 'Add test' : 'Save changes'}</button></div>
  </div>
  <c:if test="${not empty fId}"><div class="mt-2"><a href="${ctx}/app/admin/tests">Cancel edit</a></div></c:if>
</form>
<div class="card shadow-sm"><table class="table table-hover mb-0">
  <thead><tr><th>Name</th><th>Unit</th><th>Method</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="t" items="${tests}">
    <tr><td><c:out value="${t.name}"/></td><td><c:out value="${t.unit}"/></td><td><c:out value="${t.method}"/></td>
    <td class="text-end"><a href="${ctx}/app/admin/tests?edit=${t.id}">Edit</a></td></tr>
  </c:forEach>
  </tbody>
</table></div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
