<h1>Prijava</h1>
<c:if test="${not empty greska}"><p class="greska"><c:out value="${greska}"/></p></c:if>

<form method="post" action="${pageContext.request.contextPath}/prijava" class="forma">
    <input type="hidden" name="povratak" value="${fn:escapeXml(param.povratak)}">
    <label>Korisničko ime <input name="korisnickoIme" value="${fn:escapeXml(zapamcenoIme)}" autofocus></label>
    <label>Lozinka <input name="lozinka" type="password"></label>
    <label class="kvacica"><input type="checkbox" name="zapamti"> Zapamti korisničko ime</label>
    <button type="submit">Prijavi se</button>
</form>
<p class="napomena">Demo korisnici: <code>admin / admin123</code>, <code>polaznik / java2026</code></p>
