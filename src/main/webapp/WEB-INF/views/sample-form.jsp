<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="editing" value="${not empty sample}"/>
<h3 class="mb-3">${editing ? 'Edit sample' : 'Register sample'}<c:if test="${editing}"> <c:out value="${sample.sampleCode}"/></c:if></h3>
<c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>
<form method="post" action="${ctx}/app/samples/${editing ? 'edit' : 'new'}" class="card card-body shadow-sm" style="max-width:600px">
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <c:if test="${editing}"><input type="hidden" name="id" value="${sample.id}"></c:if>
  <div class="mb-3"><label class="form-label">Material</label>
    <input name="material" list="mats" class="form-control" maxlength="100" required value="<c:out value='${not empty param.material ? param.material : sample.material}'/>">
    <datalist id="mats"><c:forEach var="m" items="${materials}"><option value="<c:out value='${m}'/>"></option></c:forEach></datalist></div>
  <div class="mb-3"><label class="form-label">Batch number</label>
    <input name="batchNo" class="form-control" maxlength="50" required value="<c:out value='${not empty param.batchNo ? param.batchNo : sample.batchNo}'/>"></div>
  <div class="mb-3"><label class="form-label">Received at</label>
    <input name="receivedAt" type="datetime-local" class="form-control" required value="${not empty param.receivedAt ? param.receivedAt : (editing ? sample.receivedAt : defaultReceivedAt)}"></div>
  <div>
    <c:if test="${editing}"><div class="mb-3"><label class="form-label">Reason for change</label><input name="reason" class="form-control" maxlength="255" required value="<c:out value='${param.reason}'/>"></div></c:if>
    <button class="btn btn-primary">${editing ? 'Save changes' : 'Register'}</button>
    <a class="btn btn-link" href="${ctx}/app/samples">Cancel</a>
  </div>
</form>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

