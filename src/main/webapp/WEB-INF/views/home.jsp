<%@ include file="/WEB-INF/jspf/header.jspf" %>
<h3>Welcome, <c:out value="${sessionScope.user.fullName}"/></h3>
<p class="text-muted">Role: <span class="badge bg-primary">${sessionScope.user.role}</span></p>
<div class="row g-3">
  <div class="col-md-3"><a class="text-decoration-none" href="${ctx}/app/samples">
    <div class="card"><div class="card-body"><h6>Samples</h6><small class="text-muted">Register, test, review, approve</small></div></div></a></div>
  <c:if test="${sessionScope.user.role ne 'ANALYST'}">
    <div class="col-md-3"><a class="text-decoration-none" href="${ctx}/app/audit">
      <div class="card"><div class="card-body"><h6>Audit trail</h6><small class="text-muted">Who changed what, and why</small></div></div></a></div>
  </c:if>
  <c:if test="${sessionScope.user.role eq 'ADMIN'}">
    <div class="col-md-3"><a class="text-decoration-none" href="${ctx}/app/admin/tests">
      <div class="card"><div class="card-body"><h6>Test definitions</h6><small class="text-muted">Tests, units, methods</small></div></div></a></div>
    <div class="col-md-3"><a class="text-decoration-none" href="${ctx}/app/admin/specs">
      <div class="card"><div class="card-body"><h6>Specifications</h6><small class="text-muted">Limits per material</small></div></div></a></div>
  </c:if>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

