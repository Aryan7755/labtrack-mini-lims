<%@ include file="/WEB-INF/jspf/header.jspf" %>
<c:set var="s" value="${f.sample}"/>
<h3 class="mb-3">Enter results: <c:out value="${s.sampleCode}"/> <small class="text-muted"><c:out value="${s.material}"/></small></h3>
<c:if test="${not empty error}"><div class="alert alert-danger"><c:out value="${error}"/></div></c:if>
<form method="post" action="${ctx}/app/results">
  <input type="hidden" name="_csrf" value="${sessionScope.csrf}">
  <input type="hidden" name="id" value="${s.id}">
  <div class="card shadow-sm"><table class="table align-middle mb-0">
    <thead><tr><th>Test</th><th>Method</th><th>Specification</th><th style="width:200px">Result</th><th>Unit</th><th>Current</th></tr></thead>
    <tbody>
    <c:forEach var="row" items="${f.rows}">
      <c:set var="pname" value="t_${row.test.id}"/>
      <tr class="${row.result.outcome eq 'FAIL' ? 'table-danger' : ''}">
        <td><c:out value="${row.test.name}"/></td>
        <td class="text-muted small"><c:out value="${row.test.method}"/></td>
        <td><c:out value="${row.range}"/></td>
        <td><input name="${pname}" type="number" step="any" class="form-control"
             value="<c:out value='${not empty param[pname] ? param[pname] : row.valueText}'/>"></td>
        <td><c:out value="${row.test.unit}"/></td>
        <td><c:if test="${not empty row.result}">
          <span class="badge bg-${row.result.outcome eq 'FAIL' ? 'danger' : 'success'}">${row.result.outcome eq 'FAIL' ? 'OOS' : row.result.outcome}</span>
        </c:if></td>
      </tr>
    </c:forEach>
    </tbody>
  </table></div>
  <div class="mt-3 mb-3" style="max-width:600px"><label class="form-label">Reason for change <span class="text-muted small">(required when changing a saved result)</span></label>
    <input name="reason" class="form-control" maxlength="255" value="<c:out value='${param.reason}'/>"></div>
  <div class="mt-3">
    <button class="btn btn-primary">Save results</button>
    <a class="btn btn-link" href="${ctx}/app/samples/view?id=${s.id}">Cancel</a>
  </div>
  <div class="form-text mt-2">Leave a field empty to skip it for now. Up to 4 decimal places. Values are compared to the limits automatically.</div>
</form>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>

