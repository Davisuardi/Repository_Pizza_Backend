package com.integrador.api.pizza.service;

import net.sf.jasperreports.engine.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import javax.sql.DataSource;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.util.Map;

@Service
public class RelatorioService {
    private final DataSource dataSource;

    @Autowired
    public RelatorioService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void gerarRelatorio(String nomeRelatorio, Map<String, Object> parametros, OutputStream outputStream) throws JRException {
        String caminhoJasper = "/relatorios/" + nomeRelatorio + ".jasper";
        try (Connection conexao = dataSource.getConnection()) {
            InputStream relatorioStream = getClass().getResourceAsStream(caminhoJasper);
            if (relatorioStream == null) {
                throw new JRException("Relatório não encontrado no caminho: " + caminhoJasper);
            }
            JasperPrint impressao = JasperFillManager.fillReport(relatorioStream, parametros, conexao);
            JasperExportManager.exportReportToPdfStream(impressao, outputStream);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar o relatório: " + e.getMessage(), e);
        }
    }
}


