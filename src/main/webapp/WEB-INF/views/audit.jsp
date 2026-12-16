<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<h3 class="mb-3">Audit trail</h3>
<form method="get" action="${ctx}/app/audit" class="row g-2 mb-3">
  <div class="col-md-4"><input name="sample" value="<c:out value='${fSample}'/>" class="form-control" placeholder="Sample code, e.g. LT-2026-0001"></div>
  <div class="col-md-3"><select name="user" class="form-select">
    <option value="">All users</option>
    <c:forEach var="usr" items="${users}"><option value="${usr.id}" ${usr.id eq fUser ? 'selected' : ''}><c:out value="${usr.fullName}"/></option></c:forEach>
  </select></div>
  <div class="col-md-2"><button class="btn btn-outline-primary w-100">Filter</button></div>
</form>
<div class="card shadow-sm"><table class="table table-sm table-hover mb-0">
  <thead><tr><th>When</th><th>User</th><th>Sample</th><th>Field</th><th>Change</th><th>Reason</th></tr></thead>
  <tbody>
  <c:forEach var="a" items="${rows}">
    <tr>
      <td class="text-nowrap">${fn:replace(a.changedAt, 'T', ' ')}</td>
      <td><c:out value="${a.changedByName}"/></td>
      <td><a href="${ctx}/app/samples/view?id=${a.entityId}"><c:out value="${a.sampleCode}"/></a></td>
      <td><c:out value="${a.fieldName}"/></td>
      <td><span class="text-muted"><c:out value="${empty a.oldValue ? '(none)' : a.oldValue}"/></span> -&gt; <strong><c:out value="${a.newValue}"/></strong></td>
      <td><c:out value="${a.reason}"/></td>
    </tr>
  </c:forEach>
  <c:if test="${empty rows}"><tr><td colspan="6" class="text-center text-muted py-4">No audit entries found</td></tr></c:if>
  </tbody>
</table></div>
<p class="text-muted small mt-2">Showing the latest 200 matching entries.</p>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
