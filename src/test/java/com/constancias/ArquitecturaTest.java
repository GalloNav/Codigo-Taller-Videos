package com.constancias;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ArquitecturaTest {
 @Test void crucesEntreModulosSoloPorApi() throws Exception {
  var raiz=Path.of("src/main/java/com/constancias");
  try(var archivos=Files.walk(raiz)){
   for(var p:archivos.filter(p->p.toString().endsWith(".java")).toList()){
    var modulo=raiz.relativize(p).getName(0).toString();
    var m=java.util.regex.Pattern.compile("import[ ]+com[.]constancias[.](alumnos|constancias|notificaciones)[.]([^;]+);").matcher(Files.readString(p));
    while(m.find()) if(!m.group(1).equals(modulo)) assertTrue(m.group(2).startsWith("api."),p+": "+m.group());
   }
  }
 }
 @Test void emisionNoDependeDelLog() throws Exception {
  var codigo=Files.readString(Path.of("src/main/java/com/constancias/constancias/application/EmisionService.java"));
  assertFalse(codigo.contains("NotificadorLog")); assertFalse(codigo.contains("Logger"));
 }
}
