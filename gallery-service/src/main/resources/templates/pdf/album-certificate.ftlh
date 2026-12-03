<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
<meta charset="UTF-8"/>
<title>Довідка про альбом</title>
<#include "styles.ftlh">
</head>
<body>
<h1>Довідка про альбом «${doc.title}»</h1>
<div class="meta">Номер довідки: ${doc.number}<br/>Сформовано: ${doc.generatedAt}</div>
<table>
<thead><tr><th>Показник</th><th>Значення</th></tr></thead>
<tbody>
<tr><td>Власник</td><td>${doc.owner}</td></tr>
<tr><td>Альбом створено</td><td>${doc.createdAt}</td></tr>
<tr><td>Кількість фото</td><td>${doc.photoCount?c}</td></tr>
<tr><td>Публічних фото</td><td>${doc.publicCount?c}</td></tr>
</tbody>
</table>
<div class="total">Документ сформовано автоматично й не потребує підпису.</div>
</body>
</html>
