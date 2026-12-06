<h1>Popis knjiga</h1>

<c:if test="${not empty poruka}">
    <p class="poruka"><c:out value="${poruka}"/></p>
</c:if>

<form method="get" action="${pageContext.request.contextPath}/knjige" class="trazi">
    <input type="search" name="pojam" value="${fn:escapeXml(pojam)}" placeholder="Naslov ili autor…">
    <button type="submit">Traži</button>
    <a class="gumb" href="${pageContext.request.contextPath}/knjige/nova">+ Nova knjiga</a>
</form>

<table>
    <thead><tr><th>Naslov</th><th>Autor</th><th>Godina</th><th>ISBN</th></tr></thead>
    <tbody>
    <c:forEach var="k" items="${knjige}">
        <tr>
            <td><a href="${pageContext.request.contextPath}/knjige/detalji?id=${k.id}"><c:out value="${k.naslov}"/></a></td>
            <td><c:out value="${k.autor}"/></td>
            <td>${k.godinaIzdanja}</td>
            <td><c:out value="${k.isbn}"/></td>
        </tr>
    </c:forEach>
    <c:if test="${empty knjige}">
        <tr><td colspan="4">Nema knjiga koje odgovaraju pretrazi.</td></tr>
    </c:if>
    </tbody>
</table>
<p class="napomena">Ukupno: ${fn:length(knjige)} · Zadnja pregledana knjiga (kolačić): ${empty cookie.zadnjaKnjiga ? '-' : cookie.zadnjaKnjiga.value}</p>
