<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="role" value="${sessionScope.user.role}"/>
<h3>Welcome, <c:out value="${sessionScope.user.fullName}"/></h3>
<p class="text-muted">Role: <span class="badge bg-primary">${role}</span></p>
<div class="row g-3">
  <c:if test="${role eq 'ANALYST' or role eq 'ADMIN'}">
    <div class="col-md-3"><div class="card"><div class="card-body"><h6>Samples and Results</h6><small class="text-muted">Coming in Phase 4</small></div></div></div>
  </c:if>
  <c:if test="${role eq 'REVIEWER' or role eq 'ADMIN'}">
    <div class="col-md-3"><div class="card"><div class="card-body"><h6>Review</h6><small class="text-muted">Coming in Phase 4</small></div></div></div>
  </c:if>
  <c:if test="${role eq 'APPROVER' or role eq 'ADMIN'}">
    <div class="col-md-3"><div class="card"><div class="card-body"><h6>Approve</h6><small class="text-muted">Coming in Phase 4</small></div></div></div>
  </c:if>
  <c:if test="${role eq 'ADMIN'}">
    <div class="col-md-3"><div class="card"><div class="card-body"><h6>Administration</h6><small class="text-muted">Coming in Phase 5</small></div></div></div>
  </c:if>
</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
