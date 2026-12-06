<c:if test="${not empty sessionScope.poruka}">
    <p class="poruka"><c:out value="${sessionScope.poruka}"/></p>
    <c:remove var="poruka" scope="session"/>
</c:if>

<h1><c:out value="${knjiga.naslov}"/></h1>
<dl>
    <dt>Autor</dt><dd><c:out value="${knjiga.autor}"/></dd>
    <dt>Godina izdanja</dt><dd>${knjiga.godinaIzdanja}</dd>
    <dt>ISBN</dt><dd><c:out value="${knjiga.isbn}"/></dd>
</dl>

<p>
    <a class="gumb" href="${pageContext.request.contextPath}/knjige/uredi?id=${knjiga.id}">Uredi</a>
    <form class="inline" method="post" action="${pageContext.request.contextPath}/knjige/obrisi"
          onsubmit="return confirm('Obrisati knjigu?')">
        <input type="hidden" name="id" value="${knjiga.id}">
        <button type="submit" class="opasno">Obriši</button>
    </form>
    <a href="${pageContext.request.contextPath}/knjige">← Natrag na popis</a>
</p>
