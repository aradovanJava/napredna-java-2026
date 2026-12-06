<c:if test="${not empty poruka}">
    <p class="poruka"><c:out value="${poruka}"/></p>
</c:if>

<h1><c:out value="${knjiga.naslov}"/></h1>
<dl>
    <dt>Autor</dt><dd><c:out value="${knjiga.autor}"/></dd>
    <dt>Godina izdanja</dt><dd>${knjiga.godinaIzdanja}</dd>
    <dt>ISBN</dt><dd><c:out value="${knjiga.isbn}"/></dd>
</dl>

<p>
    <a class="gumb" href="<c:url value='/knjige/${knjiga.id}/uredi'/>">Uredi</a>
    <form class="inline" method="post" action="<c:url value='/knjige/${knjiga.id}/obrisi'/>"
          onsubmit="return confirm('Obrisati knjigu?')">
        <button type="submit" class="opasno">Obriši</button>
    </form>
    <a href="<c:url value='/knjige'/>">← Natrag na popis</a>
</p>
