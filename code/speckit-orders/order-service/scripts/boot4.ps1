param([Parameter(Mandatory)][string]$Starter, [Parameter(Mandatory)][string]$Destination)
$ErrorActionPreference = 'Stop'
$homeDir = (Resolve-Path "$PSScriptRoot/..").Path
$source = (Resolve-Path $Starter).Path
$dest = [IO.Path]::GetFullPath($Destination, $PWD.Path)
if ((Test-Path $dest) -or $dest.StartsWith($homeDir + [IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)) {
    throw 'Choose a new directory outside the workshop'
}
[xml]$generated = Get-Content -Raw "$source/pom.xml"
$version = [string]$generated.project.parent.version
if ($version -notmatch '^4\.\d+\.\d+$' -or $generated.project.properties.'java.version' -ne '25') {
    throw 'Generate a stable Boot 4 Maven project for Java 25 at Spring Initializr'
}
foreach ($file in 'mvnw','mvnw.cmd','.mvn/wrapper/maven-wrapper.properties') {
    if (!(Test-Path "$source/$file")) { throw "Missing wrapper component $file" }
}
[void](New-Item -ItemType Directory $dest)
foreach ($path in 'src','specs','scripts','.claude','.specify','.vscode','docs','SPEC-KIT-LICENSE','.gitignore','CLAUDE.md','README.md') {
    Copy-Item -LiteralPath "$homeDir/$path" -Destination $dest -Recurse -Force
}
foreach ($path in 'mvnw','mvnw.cmd','.mvn') {
    Copy-Item -LiteralPath "$source/$path" -Destination $dest -Recurse -Force
}
$pom = (Get-Content "$homeDir/pom.xml" -Raw).Replace("`r`n","`n").Replace('3.5.7',$version).Replace('>21<','>25<')
$pom = $pom -replace '(?s)  <dependencyManagement>.*?</dependencyManagement>',''
$pom = $pom -replace '(?s)    <dependency>\s*<groupId>io.zonky.test</groupId>.*?</dependency>',''
$pom = $pom.Replace('spring-boot-starter-web<','spring-boot-starter-webmvc<')
$pom = $pom.Replace('org.flywaydb</groupId>'+"`n"+'      <artifactId>flyway-core', 'org.springframework.boot</groupId>'+"`n"+'      <artifactId>spring-boot-starter-flyway')
$pom = $pom -replace '(?s)org.testcontainers</groupId>\s*<artifactId>postgresql<','org.testcontainers</groupId><artifactId>testcontainers-postgresql<'
$extras = foreach ($artifact in 'webmvc','data-jpa') {
    "<dependency><groupId>org.springframework.boot</groupId><artifactId>spring-boot-starter-$artifact-test</artifactId><scope>test</scope></dependency>"
}
$pom = $pom.Replace('  </dependencies>'+"`n"+'  <build>', ($extras -join "`n")+"`n  </dependencies>`n  <build>")
if (!$pom.Contains('starter-webmvc-test') -or !$pom.Contains('starter-flyway')) { throw 'Unexpected POM layout' }
[xml]$check = $pom
Set-Content "$dest/pom.xml" $pom
$tests = "$dest/src/test/java/com/example/orders"
foreach ($file in Get-ChildItem "$tests/*.java") {
    $text = (Get-Content $file.FullName -Raw).Replace('boot.test.autoconfigure.web.servlet','boot.webmvc.test.autoconfigure')
    $text = $text.Replace('boot.test.autoconfigure.orm.jpa','boot.data.jpa.test.autoconfigure').Replace('boot.test.autoconfigure.jdbc','boot.jdbc.test.autoconfigure')
    Set-Content $file.FullName $text
}
@'
package com.example.orders;

import org.testcontainers.postgresql.PostgreSQLContainer;

final class TestDatabase implements AutoCloseable {
    private final PostgreSQLContainer pg = new PostgreSQLContainer("postgres:16.12");
    final String url, user, password;
    TestDatabase() {
        pg.start();
        url = pg.getJdbcUrl();
        user = pg.getUsername();
        password = pg.getPassword();
    }
    public void close() { pg.stop(); }
}
'@ | Set-Content "$tests/TestDatabase.java"
"Java 25 and Spring Boot $version exercise. Run .\mvnw.cmd -Pops clean verify with Docker running. Use docs/WORKSHOP.md for the course." | Set-Content "$dest/BUILD-BOOT4.txt"
Write-Output "Prepared $dest. Review dependencies and run verification before use."
