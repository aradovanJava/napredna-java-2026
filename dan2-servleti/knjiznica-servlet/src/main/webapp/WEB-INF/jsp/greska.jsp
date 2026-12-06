<%@ page isErrorPage="true" %>
<h1>Ups! Greška ${requestScope['jakarta.servlet.error.status_code']}</h1>
<p><c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
<p>Zatražena adresa: <code><c:out value="${requestScope['jakarta.servlet.error.request_uri']}"/></code></p>
<p><a href="${pageContext.request.contextPath}/knjige">Povratak na popis knjiga</a></p>
