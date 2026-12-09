package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.dto.CandidatoEvaluacionDTO;
import ar.edu.utn.grupo27.evaluaciones.entidades.ArchivoExcel;
import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.springframework.stereotype.Component;
@Component
public class ExportadorClavesExcel {
    public String generarNombreArchivo(String puesto,OffsetDateTime fecha){
        String seguro=puesto.replace((char)92,'_').replaceAll("[\\/:*?\"<>|\\p{Cntrl}]","_").strip();
        if(seguro.isBlank()) seguro="Puesto";
        if(seguro.length()>100) seguro=seguro.substring(0,100);
        return fecha.atZoneSameInstant(ZoneId.of("America/Argentina/Cordoba")).format(DateTimeFormatter.ofPattern("uuuu-MM-dd-HH-mm"))+"-"+seguro+".xls";
    }
    public ArchivoExcel exportarClaves(List<CandidatoEvaluacionDTO> candidatos,String puesto,OffsetDateTime fecha) throws IOException {
        try(var libro=new HSSFWorkbook();var salida=new ByteArrayOutputStream()){
            var hoja=libro.createSheet("Candidatos"); var h=hoja.createRow(0);
            String[] nombres={"Apellido","Nombre","Tipo documento","Nro documento","Clave de ingreso"};
            var estilo=libro.createCellStyle();var fuente=libro.createFont();fuente.setBold(true);estilo.setFont(fuente);
            for(int k=0;k<nombres.length;k++){var celda=h.createCell(k);celda.setCellValue(nombres[k]);celda.setCellStyle(estilo);}
            int n=1;for(var c:candidatos){var fila=hoja.createRow(n++);String[] valores={c.getApellido(),c.getNombre(),c.getTipoDocumento().name(),c.getNroDocumento(),c.getClaveAcceso()};for(int k=0;k<valores.length;k++)fila.createCell(k).setCellValue(valores[k]);}
            hoja.createFreezePane(0,1);for(int k=0;k<5;k++)hoja.setColumnWidth(k,Math.min(255*256,(k<2?32:22)*256));
            libro.write(salida); return new ArchivoExcel(generarNombreArchivo(puesto,fecha),salida.toByteArray());
        }
    }
}
