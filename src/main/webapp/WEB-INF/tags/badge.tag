<%@ tag body-content="empty" %>
<%@ attribute name="status" required="true" type="java.lang.Object" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="cls" value="${status eq 'APPROVED' ? 'success' : (status eq 'REVIEWED' ? 'info text-dark' : (status eq 'IN_TESTING' ? 'warning text-dark' : 'secondary'))}"/>
<span class="badge bg-${cls}">${status}</span>
