<%-- Spring form tagovi automatski popunjavaju vrijednosti i prikazuju greške validacije --%>
<h1>${empty knjiga.id ? 'Nova knjiga' : 'Uređivanje knjige'}</h1>

<c:url var="akcija" value="${empty knjiga.id ? '/knjige/nova' : '/knjige/'.concat(knjiga.id).concat('/uredi')}"/>
<form:form modelAttribute="knjiga" action="${akcija}" method="post" cssClass="forma">
    <label>Naslov <form:input path="naslov"/></label>
    <form:errors path="naslov" cssClass="greska"/>

    <label>Autor <form:input path="autor"/></label>
    <form:errors path="autor" cssClass="greska"/>

    <label>Godina izdanja <form:input path="godinaIzdanja" type="number"/></label>
    <form:errors path="godinaIzdanja" cssClass="greska"/>

    <label>ISBN <form:input path="isbn"/></label>
    <form:errors path="isbn" cssClass="greska"/>

    <button type="submit">Spremi</button>
    <a href="<c:url value='/knjige'/>">Odustani</a>
</form:form>
