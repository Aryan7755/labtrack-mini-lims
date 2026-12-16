<%@ include file="/WEB-INF/jspf/header.jspf" %>
<h3>Welcome, <c:out value="${sessionScope.user.fullName}"/></h3>
<p class="text-muted">Role: <span class="badge bg-primary">${sessionScope.user.role}</span></p>
<div class="row g-3">
  <div class="col-md-3"><a class="text-decoration-none" href="${ctx}/app/samples">
    <div class="card"><div class="card-body"><h6>Samples</h6><small class="text-muted">Register, test, review, approve</small></div></div></a></div>
  <c:if test="${sessionScope.user.role eq 'ADMIN'}">
    <div class="col-md-3"><div class="card"><div class="card-body"><h6>Administration</h6><small class="text-muted">Coming in Phase 5</small></div></div></div>
  </c:if>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
