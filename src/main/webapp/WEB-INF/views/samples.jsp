<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h3 class="m-0">Samples</h3>
  <c:if test="${sessionScope.user.role eq 'ANALYST' or sessionScope.user.role eq 'ADMIN'}">
    <a class="btn btn-primary" href="${ctx}/app/samples/new">+ Register sample</a>
  </c:if>
</div>
<form method="get" action="${ctx}/app/samples" class="row g-2 mb-3">
  <div class="col-md-5"><input name="q" value="<c:out value='${q}'/>" class="form-control" placeholder="Search code, material or batch"></div>
  <div class="col-md-3"><select name="status" class="form-select">
    <option value="">All statuses</option>
    <c:forEach var="st" items="${statuses}"><option value="${st}" ${st eq fStatus ? 'selected' : ''}>${st}</option></c:forEach>
  </select></div>
  <div class="col-md-2"><button class="btn btn-outline-primary w-100">Filter</button></div>
</form>
<div class="card shadow-sm"><table class="table table-hover mb-0">
  <thead><tr><th>Code</th><th>Material</th><th>Batch</th><th>Received</th><th>Status</th></tr></thead>
  <tbody>
  <c:forEach var="s" items="${pg.items}">
    <tr>
      <td><a href="${ctx}/app/samples/view?id=${s.id}"><c:out value="${s.sampleCode}"/></a></td>
      <td><c:out value="${s.material}"/></td>
      <td><c:out value="${s.batchNo}"/></td>
      <td>${fn:replace(s.receivedAt, 'T', ' ')}</td>
      <td><t:badge status="${s.status}"/></td>
    </tr>
  </c:forEach>
  <c:if test="${empty pg.items}"><tr><td colspan="5" class="text-center text-muted py-4">No samples found</td></tr></c:if>
  </tbody>
</table></div>
<p class="text-muted small mt-2">${pg.total} sample(s)</p>
<c:if test="${pg.pages > 1}">
<nav><ul class="pagination">
  <c:forEach begin="1" end="${pg.pages}" var="i">
    <c:url var="href" value="/app/samples"><c:param name="q" value="${q}"/><c:param name="status" value="${fStatus}"/><c:param name="page" value="${i}"/></c:url>
    <li class="page-item ${i == pg.page ? 'active' : ''}"><a class="page-link" href="${href}">${i}</a></li>
  </c:forEach>
</ul></nav>
</c:if>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
