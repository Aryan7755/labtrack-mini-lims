<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="s" value="${d.sample}"/>
<c:if test="${not empty flashOk}"><div class="alert alert-success"><c:out value="${flashOk}"/></div></c:if>
<c:if test="${not empty flashError}"><div class="alert alert-danger"><c:out value="${flashError}"/></div></c:if>
<div class="d-flex justify-content-between align-items-center mb-3">
  <h3 class="m-0"><c:out value="${s.sampleCode}"/> <t:badge status="${s.status}"/></h3>
  <div>
    <a class="btn btn-outline-secondary btn-sm" href="${ctx}/app/samples">Back to list</a>
    <c:if test="${sessionScope.user.role ne 'ANALYST'}"><a class="btn btn-outline-secondary btn-sm" href="${ctx}/app/audit?sample=<c:out value='${s.sampleCode}'/>">Audit trail</a></c:if>
    <c:if test="${canEdit}"><a class="btn btn-outline-primary btn-sm" href="${ctx}/app/samples/edit?id=${s.id}">Edit</a></c:if> <c:if test="${canResults}"><a class="btn btn-success btn-sm" href="${ctx}/app/results?id=${s.id}">Enter results</a></c:if>
  </div>
</div>
<div class="row g-3">
  <div class="col-md-5"><div class="card shadow-sm"><div class="card-body">
    <h6 class="text-muted">Details</h6>
    <dl class="row mb-0">
      <dt class="col-4">Material</dt><dd class="col-8"><c:out value="${s.material}"/></dd>
      <dt class="col-4">Batch</dt><dd class="col-8"><c:out value="${s.batchNo}"/></dd>
      <dt class="col-4">Received</dt><dd class="col-8">${fn:replace(s.receivedAt, 'T', ' ')}</dd>
    </dl>
  </div></div></div>
  <div class="col-md-7">
    <c:if test="${not empty transitions}">
    <div class="card shadow-sm mb-3"><div class="card-body">
      <h6 class="text-muted">Actions</h6>
      <c:forEach var="tr" items="${transitions}">
        <form method="post" action="${ctx}/app/samples/transition" class="d-flex gap-2 mb-2">
          <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
          <input type="hidden" name="id" value="${s.id}">
          <input type="hidden" name="to" value="${tr.to}">
          <c:if test="${tr.needsReason}"><input name="reason" class="form-control" maxlength="255" placeholder="Reason (required)" required></c:if>
          <c:choose>
            <c:when test="${tr.to eq 'APPROVED' and not reauthActive}"><a class="btn btn-primary text-nowrap" href="${ctx}/app/reauth?id=${s.id}">Approve (confirm password)</a></c:when>
            <c:otherwise><button class="btn ${tr.needsReason ? 'btn-outline-danger' : 'btn-primary'} text-nowrap">${tr.label}</button></c:otherwise>
          </c:choose>
        </form>
      </c:forEach>
    </div></div>
    </c:if>
    <div class="card shadow-sm"><div class="card-body">
      <h6 class="text-muted">Test results</h6><p class="small text-muted mb-2">${fn:length(d.results)} of ${d.required} required tests entered<c:if test="${d.oos > 0}"> - <span class="text-danger fw-bold">${d.oos} out of specification</span></c:if></p>
      <c:choose>
        <c:when test="${empty d.results}"><p class="text-muted mb-0">No results entered yet.</p></c:when>
        <c:otherwise>
          <table class="table table-sm mb-0"><thead><tr><th>Test</th><th>Result</th><th>Outcome</th></tr></thead><tbody>
          <c:forEach var="r" items="${d.results}">
            <tr class="${r.outcome eq 'FAIL' ? 'table-danger' : ''}"><td><c:out value="${r.testName}"/></td>
            <td>${r.resultValue} <c:out value="${r.unit}"/></td>
            <td><span class="badge bg-${r.outcome eq 'FAIL' ? 'danger' : (r.outcome eq 'PASS' ? 'success' : 'secondary')}">${r.outcome eq 'FAIL' ? 'OOS' : r.outcome}</span></td></tr>
          </c:forEach>
          </tbody></table>
        </c:otherwise>
      </c:choose>
    </div></div>
  </div>
</div>
<div class="card shadow-sm mt-3"><div class="card-body">
  <h6 class="text-muted">Status history</h6>
  <ul class="list-group list-group-flush">
  <c:forEach var="h" items="${d.history}">
    <li class="list-group-item px-0">
      <strong>${empty h.fromStatus ? 'NEW' : h.fromStatus} -&gt; ${h.toStatus}</strong>
      <span class="text-muted">by <c:out value="${h.changedByName}"/> on ${fn:replace(h.changedAt, 'T', ' ')}</span>
      <c:if test="${not empty h.reason}"><div class="small">Reason: <c:out value="${h.reason}"/></div></c:if>
    </li>
  </c:forEach>
  </ul>
</div></div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>


