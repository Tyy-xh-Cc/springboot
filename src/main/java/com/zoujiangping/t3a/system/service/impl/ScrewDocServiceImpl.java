package com.zoujiangping.t3a.system.service.impl;

import cn.smallbun.screw.core.Configuration;
import cn.smallbun.screw.core.engine.EngineConfig;
import cn.smallbun.screw.core.engine.EngineFileType;
import cn.smallbun.screw.core.engine.EngineTemplateType;
import cn.smallbun.screw.core.execute.DocumentationExecute;
import cn.smallbun.screw.core.process.ProcessConfig;
import com.alibaba.druid.filter.config.ConfigTools;
import com.zaxxer.hikari.HikariDataSource;
import com.zoujiangping.t3a.common.config.ScrewDocConfig;
import com.zoujiangping.t3a.common.exception.BizException;
import com.zoujiangping.t3a.common.rest.ApiCode;
import com.zoujiangping.t3a.system.service.IScrewDocService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.zoujiangping.t3a.common.util.BizLogUtil.bizWarn;

/**
 * 数据库文档生成服务
 * 使用 Screw 工具生成数据库结构文档
 */
@Service
@Slf4j
// @RequriedArgsConstructor 不能用 bean of type 'java.lang.String' that could not be found.
@RequiredArgsConstructor
public class ScrewDocServiceImpl implements IScrewDocService {

    @Value("${spring.datasource.druid.publicKey}")
    private  String publicKey;
    private final DataSourceProperties dataSourceProperties;
    private final ScrewDocConfig screwDocConfig;

    //public ScrewDocServiceImpl(@Value("${spring.datasource.druid.publicKey}") String publicKey, DataSourceProperties dataSourceProperties, ScrewDocConfig screwDocConfig){
    //    this.publicKey = publicKey;
    //    this.dataSourceProperties = dataSourceProperties;
    //    this.screwDocConfig =screwDocConfig;
    //}

    @Override
    public Path generateDoc() {
        HikariDataSource hikariDataSource = new HikariDataSource();
        try {
            // 1. 创建临时 Hikari 数据源
            hikariDataSource.setJdbcUrl(dataSourceProperties.getUrl());
            hikariDataSource.setUsername(dataSourceProperties.getUsername());
            String  password = ConfigTools.decrypt(publicKey, dataSourceProperties.getPassword());
            hikariDataSource.setPassword(password);
            hikariDataSource.setDriverClassName(dataSourceProperties.getDriverClassName());

            // 2. 构建输出目录
            Path dir = Paths.get(screwDocConfig.getOutputDir());
            Files.createDirectories(dir);

            // 3. 动态文件名（带时间戳 → 避免冲突）
            String actualFileName = screwDocConfig.isUseTimestamp()
                    ? screwDocConfig.getFileName()+"_"+screwDocConfig.getVersion() + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))
                    : screwDocConfig.getFileName()+"_"+screwDocConfig.getVersion() ;

            // 4. 预期 HTML 路径
            Path htmlPath = dir.resolve(actualFileName + ".html");

            // 如果不用时间戳，清理旧文件避免 Screw 自动重命名
            if (!screwDocConfig.isUseTimestamp()) {
                cleanupFileIfExists(htmlPath);
            }

            // 5. 引擎配置
            EngineConfig engineConfig = EngineConfig.builder()
                    .fileOutputDir(screwDocConfig.getOutputDir())
                    .openOutputDir(false)
                    // 注意：不带 .html
                    .fileName(actualFileName)
                    .fileType(EngineFileType.HTML)
                    .produceType(EngineTemplateType.freemarker)
                    .build();

            // 6. 表白名单
            List<String> coreTables = Arrays.asList("sys_user");
            List<String> extraTables = screwDocConfig.getIncludeTables();
            List<String> whiteTables = new ArrayList<>(coreTables);
            whiteTables.addAll(extraTables);

            // 7. 生成配置
            ProcessConfig processConfig = ProcessConfig.builder()
                    .designatedTableName(whiteTables)
                    .build();

            // 8. 全局配置
            Configuration config = Configuration.builder()
                    .version(screwDocConfig.getVersion())
                    .description(screwDocConfig.getDescription())
                    .dataSource(hikariDataSource)
                    .engineConfig(engineConfig)
                    .produceConfig(processConfig)
                    .build();

            // 9. 执行生成
            new DocumentationExecute(config).execute();

            // 10. 验证文件存在（防御性编程）
            if (!Files.exists(htmlPath)) {
                bizWarn(ApiCode.GENERATE_DB_DOC_ERROR, htmlPath);
                throw new BizException(ApiCode.GENERATE_DB_DOC_ERROR);
            }

            return htmlPath;

        } catch (Exception ex) {
            bizWarn(ApiCode.GENERATE_DB_DOC_ERROR, ex.getMessage());
            throw new BizException(ApiCode.GENERATE_DB_DOC_ERROR);
        } finally {
            try {
                hikariDataSource.close();
            } catch (Exception ex) {
                bizWarn(ApiCode.CLOSE_DATA_SOURCE_ERROR, ex);
            }
        }
    }

    /**
     * 如果文件存在则删除，确保 Screw 生成预期文件名（仅用于非时间戳模式）
     */
    private void cleanupFileIfExists(Path path) {
        try {
            if (Files.exists(path)) {
                Files.delete(path);
                bizWarn(ApiCode.DELETED_DB_DOC, path);
            }
        } catch (IOException ex) {
            bizWarn(ApiCode.UNDELETED_DB_DOC, path,ex);
        }
    }
}
