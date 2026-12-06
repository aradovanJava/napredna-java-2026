<%@ page isErrorPage="true" %>
<c:set var="kod" value="${not empty status ? status : requestScope['jakarta.servlet.error.status_code']}"/>
<c:set var="adresa" value="${not empty uri ? uri : requestScope['jakarta.servlet.error.request_uri']}"/>
<h1>Ups! Greška ${kod}</h1>
<p><c:out value="${not empty poruka ? poruka : requestScope['jakarta.servlet.error.message']}"/></p>
<p>Zatražena adresa: <code><c:out value="${adresa}"/></code></p>
<p><a href="<c:url value='/knjige'/>">Povratak na popis knjiga</a></p>
