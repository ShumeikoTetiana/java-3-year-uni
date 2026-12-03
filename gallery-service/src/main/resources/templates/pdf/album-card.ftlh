<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<meta charset="UTF-8"/>
<title>${doc.title}</title>
<#include "styles.ftlh">
</head>
<body>
<h1>Альбом «${doc.title}»</h1>
<div class="meta">Власник: ${doc.owner}<br/>Сформовано: ${doc.generatedAt}</div>
<table>
<thead><tr><th>№</th><th>Назва</th><th>Доступ</th><th>Теги</th><th>Створено</th></tr></thead>
<tbody>
<#list doc.rows as r>
<tr><td>${r.number?c}</td><td>${r.title}</td><td>${r.access}</td><td>${r.tags}</td><td>${r.createdAt}</td></tr>
<#else>
<tr><td colspan="5">Фотографій немає</td></tr>
</#list>
</tbody>
</table>
<div class="total">Усього фото: ${doc.photoCount?c}; публічних: ${doc.publicCount?c}; спільних: ${doc.sharedCount?c}; приватних: ${doc.privateCount?c}</div>
</body>
</html>
