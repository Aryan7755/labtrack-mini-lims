<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h3 class="m-0">Specification limits</h3>
  <a class="btn btn-outline-secondary btn-sm" href="${ctx}/app/admin/tests">Test definitions</a>
</div>
<c:if test="${not empty flashOk}"><div class="alert alert-success"><c:out value="${flashOk}"/></div></c:if>
<c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>
<form method="post" action="${ctx}/app/admin/specs" class="card card-body shadow-sm mb-4">
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <div class="row g-2">
    <div class="col-md-3"><label class="form-label">Test</label>
      <select name="testDefId" class="form-select" required>
        <option value="">Select...</option>
        <c:forEach var="t" items="${tests}">
          <option value="${t.id}" ${t.id eq fTestId ? 'selected' : ''}><c:out value="${t.name}"/> (<c:out value="${t.unit}"/>)</option>
        </c:forEach>
      </select></div>
    <div class="col-md-3"><label class="form-label">Material</label>
      <input name="material" list="mats" class="form-control" maxlength="100" required value="<c:out value='${fMaterial}'/>">
      <datalist id="mats"><c:forEach var="m" items="${materials}"><option value="<c:out value='${m}'/>"></option></c:forEach></datalist></div>
    <div class="col-md-2"><label class="form-label">Minimum</label>
      <input name="minValue" type="number" step="any" class="form-control" value="<c:out value='${fMin}'/>"></div>
    <div class="col-md-2"><label class="form-label">Maximum</label>
      <input name="maxValue" type="number" step="any" class="form-control" value="<c:out value='${fMax}'/>"></div>
    <div class="col-md-2 d-flex align-items-end"><button class="btn btn-primary w-100">Save spec</button></div>
  </div>
  <div class="form-text mt-2">Leave minimum or maximum empty for a one-sided limit. Limits are inclusive. Saving an existing test and material pair updates it.</div>
</form>
<div class="card shadow-sm"><table class="table table-hover mb-0">
  <thead><tr><th>Material</th><th>Test</th><th>Limits</th><th></th></tr></thead>
  <tbody>
  <c:forEach var="r" items="${specs}">
    <c:url var="ed" value="/app/admin/specs"><c:param name="testId" value="${r.spec.testDefId}"/><c:param name="material" value="${r.spec.material}"/></c:url>
    <tr><td><c:out value="${r.spec.material}"/></td><td><c:out value="${r.testName}"/></td>
    <td><c:out value="${r.range}"/></td><td class="text-end"><a href="${ed}">Edit</a></td></tr>
  </c:forEach>
  </tbody>
</table></div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
