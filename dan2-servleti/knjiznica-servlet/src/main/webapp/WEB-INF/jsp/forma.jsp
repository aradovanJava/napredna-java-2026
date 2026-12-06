<h1>${empty knjiga.id ? 'Nova knjiga' : 'Uređivanje knjige'}</h1>

<form method="post" action="${pageContext.request.contextPath}/knjige/${empty knjiga.id ? 'nova' : 'uredi'}" class="forma">
    <input type="hidden" name="id" value="${knjiga.id}">

    <label>Naslov
        <input name="naslov" value="${fn:escapeXml(knjiga.naslov)}">
    </label>
    <c:if test="${not empty greske.naslov}"><span class="greska">${greske.naslov}</span></c:if>

    <label>Autor
        <input name="autor" value="${fn:escapeXml(knjiga.autor)}">
    </label>
    <c:if test="${not empty greske.autor}"><span class="greska">${greske.autor}</span></c:if>

    <label>Godina izdanja
        <input name="godinaIzdanja" type="number" value="${knjiga.godinaIzdanja}">
    </label>
    <c:if test="${not empty greske.godinaIzdanja}"><span class="greska">${greske.godinaIzdanja}</span></c:if>

    <label>ISBN
        <input name="isbn" value="${fn:escapeXml(knjiga.isbn)}">
    </label>
    <c:if test="${not empty greske.isbn}"><span class="greska">${greske.isbn}</span></c:if>

    <button type="submit">Spremi</button>
    <a href="${pageContext.request.contextPath}/knjige">Odustani</a>
</form>
