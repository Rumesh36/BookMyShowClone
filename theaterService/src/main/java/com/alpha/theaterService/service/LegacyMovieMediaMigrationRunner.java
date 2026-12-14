package com.alpha.theaterService.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Opt-in migration runner. Disabled by default so deployments never mutate
 * existing media unless the operator explicitly enables the migration.
 */
@Component
public class LegacyMovieMediaMigrationRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(LegacyMovieMediaMigrationRunner.class);

    private final AdminService adminService;

    @Value("${MEDIA_MIGRATION_ENABLED:false}")
    private boolean migrationEnabled;

    @Value("${MEDIA_MIGRATION_CLEAR_LEGACY_BYTES:false}")
    private boolean clearLegacyBytes;

    public LegacyMovieMediaMigrationRunner(AdminService adminService) {
        this.adminService = adminService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!migrationEnabled) {
            log.info("Legacy movie media migration is disabled.");
            return;
        }
        int migrated = adminService.migrateLegacyMovieMedia(clearLegacyBytes);
        log.info("Legacy movie media migration completed. {} movie records migrated. Legacy bytea cleanup: {}",
                migrated, clearLegacyBytes);
    }
}
