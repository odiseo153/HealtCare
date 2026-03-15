package com.healthcare.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Equivalente al comando php artisan make:module {PascalCaseName}
 *
 * Uso:
 *   java CreateModule Patient
 *   java CreateModule Doctor
 *   java CreateModule Appointment
 *
 * Genera la misma estructura de tu comando Laravel:
 *   {Module}/Adapters/Controllers
 *   {Module}/Adapters/Repositories
 *   {Module}/Domain/Contracts
 *   {Module}/Domain/Entities
 *   {Module}/Domain/Services
 *   {Module}/Http/Requests
 *   {Module}/Http/Resources
 *   {Module}/{Module}ServiceProvider  → equivalente en Spring: @Configuration
 */
public class CreateModule {

    // ─── Configuración ────────────────────────────────────────────────────────
    // Cambia esta ruta a la raíz de tu proyecto
    private static final String BASE_PATH = "src/main/java/com/healthcare";
    private static final String BASE_PACKAGE = "com.healthcare";

    // ─── Colores para la consola (igual que los mensajes de Artisan) ──────────
    private static final String GREEN  = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED    = "\u001B[31m";
    private static final String CYAN   = "\u001B[36m";
    private static final String RESET  = "\u001B[0m";

    // ─── Entry point ──────────────────────────────────────────────────────────
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println(RED + "❌ Error: debes proporcionar el nombre del módulo." + RESET);
            System.out.println(YELLOW + "   Uso: java CreateModule <PascalCaseName>" + RESET);
            System.out.println(YELLOW + "   Ej:  java CreateModule Patient" + RESET);
            System.exit(1);
        }

        String moduleName = args[0];

        // Validar que sea PascalCase
        if (!moduleName.matches("[A-Z][a-zA-Z0-9]*")) {
            System.out.println(RED + "❌ Error: el nombre debe estar en PascalCase." + RESET);
            System.out.println(YELLOW + "   Correcto:   Patient, DoctorProfile, MedicalRecord" + RESET);
            System.out.println(YELLOW + "   Incorrecto: patient, doctor_profile, medicalRecord" + RESET);
            System.exit(1);
        }

        CreateModule generator = new CreateModule();
        generator.handle(moduleName);
    }

    // ─── Equivalente a handle() en Laravel ────────────────────────────────────
    public void handle(String moduleName) {
        System.out.println(CYAN + "\n🔧 Creando módulo: " + moduleName + RESET);
        System.out.println("─".repeat(50));

        List<String> directories = getModuleDirectories(moduleName);
        createDirectories(moduleName, directories);

        System.out.println();

        createModuleClassesAndInterfaces(moduleName);

        System.out.println();
        System.out.println(GREEN + "✅ Módulo " + moduleName + " creado exitosamente." + RESET);
        System.out.println("─".repeat(50));
    }

    // ─── Directorios a crear (equivalente a getModuleDirectories) ─────────────
    private List<String> getModuleDirectories(String moduleName) {
        String lower = moduleName.toLowerCase();
        return List.of(
                lower + "/adapters/controllers",
                lower + "/adapters/repositories",
                lower + "/domain/contracts",
                lower + "/domain/entities",
                lower + "/domain/services",
                lower + "/http/requests",
                lower + "/http/resources"
        );
    }

    // ─── Crear directorios (equivalente a createDirectories) ──────────────────
    private void createDirectories(String moduleName, List<String> directories) {
        for (String dir : directories) {
            Path path = Paths.get(BASE_PATH, dir);
            try {
                if (!Files.exists(path)) {
                    Files.createDirectories(path);
                    System.out.println(GREEN + "  📁 Directorio creado:  " + path + RESET);
                } else {
                    System.out.println(YELLOW + "  ⚠️  Ya existe:         " + path + RESET);
                }
            } catch (IOException e) {
                System.out.println(RED + "  ❌ Error al crear:     " + path + " → " + e.getMessage() + RESET);
            }
        }
    }

    // ─── Crear archivos (equivalente a createModuleClassesAndInterfaces) ───────
    private void createModuleClassesAndInterfaces(String moduleName) {
        String lower = moduleName.toLowerCase();
        String pkg   = BASE_PACKAGE + "." + lower;

        List<FileTemplate> files = List.of(

                // ── Controller ────────────────────────────────────────────────────
                new FileTemplate(
                        lower + "/adapters/controllers/" + moduleName + "Controller.java",
                        controllerTemplate(moduleName, pkg)
                ),

                // ── Repository (implementa el Contract) ───────────────────────────
                new FileTemplate(
                        lower + "/adapters/repositories/" + moduleName + "Repository.java",
                        repositoryTemplate(moduleName, pkg)
                ),

                // ── JpaRepository (Spring Data) ───────────────────────────────────
                new FileTemplate(
                        lower + "/adapters/repositories/" + moduleName + "JpaRepository.java",
                        jpaRepositoryTemplate(moduleName, pkg)
                ),

                // ── Entity JPA ────────────────────────────────────────────────────
                new FileTemplate(
                        lower + "/adapters/repositories/" + moduleName + "Entity.java",
                        entityJpaTemplate(moduleName, pkg)
                ),

                // ── Contract del repositorio (RepositoryPort) ─────────────────────
                new FileTemplate(
                        lower + "/domain/contracts/" + moduleName + "RepositoryPort.java",
                        repositoryPortTemplate(moduleName, pkg)
                ),

                // ── Contract del servicio (ServicePort) ───────────────────────────
                new FileTemplate(
                        lower + "/domain/contracts/" + moduleName + "ServicePort.java",
                        servicePortTemplate(moduleName, pkg)
                ),

                // ── Entidad de dominio (POJO puro, sin Spring ni JPA) ─────────────
                new FileTemplate(
                        lower + "/domain/entities/" + moduleName + ".java",
                        domainEntityTemplate(moduleName, pkg)
                ),

                // ── Servicios (equivalente a los Services de Laravel) ─────────────
                new FileTemplate(
                        lower + "/domain/services/Create" + moduleName + "Service.java",
                        createServiceTemplate(moduleName, pkg)
                ),
                new FileTemplate(
                        lower + "/domain/services/List" + moduleName + "sService.java",
                        listServiceTemplate(moduleName, pkg)
                ),
                new FileTemplate(
                        lower + "/domain/services/FindById" + moduleName + "Service.java",
                        findByIdServiceTemplate(moduleName, pkg)
                ),

                // ── Request (DTO de entrada con validaciones) ─────────────────────
                new FileTemplate(
                        lower + "/http/requests/Store" + moduleName + "Request.java",
                        requestTemplate(moduleName, pkg)
                ),

                // ── Resource (DTO de salida, equivalente al JsonResource de Laravel)
                new FileTemplate(
                        lower + "/http/resources/" + moduleName + "Resource.java",
                        resourceTemplate(moduleName, pkg)
                ),

                // ── ServiceProvider → @Configuration en Spring ────────────────────
                // En Laravel bindeas manualmente. En Spring esto es automático con
                // @Component/@Service, pero lo generamos como documentación del módulo.
                new FileTemplate(
                        lower + "/" + moduleName + "ModuleConfig.java",
                        moduleConfigTemplate(moduleName, pkg)
                )
        );

        for (FileTemplate file : files) {
            createFile(Paths.get(BASE_PATH, file.path()), file.content());
        }
    }

    // ─── Escribir archivo (equivalente a createFile en Laravel) ───────────────
    private void createFile(Path filePath, String content) {
        try {
            if (!Files.exists(filePath)) {
                Files.createDirectories(filePath.getParent());
                Files.writeString(filePath, content);
                System.out.println(GREEN + "  ✅ Archivo creado:  " + filePath + RESET);
            } else {
                System.out.println(YELLOW + "  ⚠️  Ya existe:      " + filePath + RESET);
            }
        } catch (IOException e) {
            System.out.println(RED + "  ❌ Error:           " + filePath + " → " + e.getMessage() + RESET);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // TEMPLATES — equivalente a los 'content' strings de tu comando Laravel
    // ══════════════════════════════════════════════════════════════════════════

    private String controllerTemplate(String name, String pkg) {
        return """
                package %s.adapters.controllers;

                import %s.domain.contracts.%sServicePort;
                import %s.http.requests.Store%sRequest;
                import %s.http.resources.%sResource;
                import io.swagger.v3.oas.annotations.tags.Tag;
                import jakarta.validation.Valid;
                import lombok.RequiredArgsConstructor;
                import org.springframework.data.domain.Page;
                import org.springframework.data.domain.Pageable;
                import org.springframework.data.web.PageableDefault;
                import org.springframework.http.HttpStatus;
                import org.springframework.http.ResponseEntity;
                import org.springframework.web.bind.annotation.*;

                @RestController
                @RequestMapping("/api/v1/%ss")
                @RequiredArgsConstructor
                @Tag(name = "%ss", description = "%s management")
                public class %sController {

                    private final %sServicePort service;

                    @GetMapping
                    public ResponseEntity<Page<%sResource>> getAll(
                            @PageableDefault(size = 10) Pageable pageable) {
                        // TODO: mapear a Resource
                        return ResponseEntity.ok(Page.empty());
                    }

                    @GetMapping("/{id}")
                    public ResponseEntity<%sResource> getById(@PathVariable Long id) {
                        service.findById(id);
                        // TODO: mapear a Resource
                        return ResponseEntity.ok(new %sResource());
                    }

                    @PostMapping
                    public ResponseEntity<%sResource> create(@Valid @RequestBody Store%sRequest request) {
                        // TODO: mapear request → dominio → resource
                        return ResponseEntity.status(HttpStatus.CREATED).body(new %sResource());
                    }

                    @PutMapping("/{id}")
                    public ResponseEntity<%sResource> update(
                            @PathVariable Long id,
                            @Valid @RequestBody Store%sRequest request) {
                        // TODO: implementar update
                        return ResponseEntity.ok(new %sResource());
                    }

                    @DeleteMapping("/{id}")
                    public ResponseEntity<Void> delete(@PathVariable Long id) {
                        service.delete(id);
                        return ResponseEntity.noContent().build();
                    }
                }
                """.formatted(
                pkg, pkg, name, pkg, name, pkg, name, pkg, name,  // imports
                name.toLowerCase(), name, name,                     // @RequestMapping, @Tag
                name,                                               // class name
                name,                                               // ServicePort field
                name, name,                                         // getAll
                name, name,                                         // getById
                name, name, name,                                   // create
                name, name, name,                                   // update
                name                                                // delete (Void no necesita name)
        );
    }

    private String repositoryTemplate(String name, String pkg) {
        return """
                package %s.adapters.repositories;

                import %s.domain.contracts.%sRepositoryPort;
                import %s.domain.entities.%s;
                import lombok.RequiredArgsConstructor;
                import org.springframework.data.domain.Page;
                import org.springframework.data.domain.Pageable;
                import org.springframework.stereotype.Component;

                import java.util.Optional;

                @Component
                @RequiredArgsConstructor
                public class %sRepository implements %sRepositoryPort {

                    private final %sJpaRepository jpaRepository;

                    @Override
                    public Page<%s> getAll(Pageable pageable) {
                        return jpaRepository.findAll(pageable).map(this::toDomain);
                    }

                    @Override
                    public Optional<%s> findById(Long id) {
                        return jpaRepository.findById(id).map(this::toDomain);
                    }

                    @Override
                    public %s create(%s entity) {
                        return toDomain(jpaRepository.save(toEntity(entity)));
                    }

                    // ── Mappers ───────────────────────────────────────────────
                    private %s toDomain(%sEntity e) {
                        return %s.builder()
                                .id(e.getId())
                                // TODO: mapear el resto de campos
                                .build();
                    }

                    private %sEntity toEntity(%s d) {
                        return %sEntity.builder()
                                .id(d.getId())
                                // TODO: mapear el resto de campos
                                .build();
                    }
                }
                """.formatted(
                pkg, pkg, name, pkg, name,
                name, name, name,
                name, name,
                name, name,
                name, name, name,
                name, name, name
        );
    }

    private String jpaRepositoryTemplate(String name, String pkg) {
        return """
                package %s.adapters.repositories;

                import org.springframework.data.jpa.repository.JpaRepository;

                public interface %sJpaRepository extends JpaRepository<%sEntity, Long> {
                    // TODO: agregar queries personalizados si los necesitas
                }
                """.formatted(pkg, name, name);
    }

    private String entityJpaTemplate(String name, String pkg) {
        return """
                package %s.adapters.repositories;

                import com.healthcare.shared.domain.AuditableEntity;
                import jakarta.persistence.*;
                import lombok.*;

                @Entity
                @Table(name = "%ss")
                @Getter
                @Setter
                @NoArgsConstructor
                @AllArgsConstructor
                @Builder
                public class %sEntity extends AuditableEntity {

                    @Id
                    @GeneratedValue(strategy = GenerationType.IDENTITY)
                    private Long id;

                    // TODO: agregar los campos de la tabla
                }
                """.formatted(pkg, name.toLowerCase(), name);
    }

    private String repositoryPortTemplate(String name, String pkg) {
        return """
                package %s.domain.contracts;

                import %s.domain.entities.%s;
                import org.springframework.data.domain.Page;
                import org.springframework.data.domain.Pageable;

                import java.util.Optional;

                // Equivalente a tu {Module}RepositoryPort en Laravel
                // El dominio define este contrato — la infraestructura lo implementa
                public interface %sRepositoryPort {
                    Page<%s> getAll(Pageable pageable);
                    Optional<%s> findById(Long id);
                    %s create(%s entity);
                }
                """.formatted(pkg, pkg, name, name, name, name, name, name);
    }

    private String servicePortTemplate(String name, String pkg) {
        return """
                package %s.domain.contracts;

                import %s.domain.entities.%s;
                import org.springframework.data.domain.Page;
                import org.springframework.data.domain.Pageable;

                // Equivalente al Service de Laravel pero como contrato (interface)
                // Los Controllers dependen de este contrato, no de la implementación
                public interface %sServicePort {
                    Page<%s> getAll(Pageable pageable);
                    %s findById(Long id);
                    %s create(%s entity);
                    %s update(Long id, %s entity);
                    void delete(Long id);
                }
                """.formatted(pkg, pkg, name, name, name, name, name, name, name, name);
    }

    private String domainEntityTemplate(String name, String pkg) {
        return """
                package %s.domain.entities;

                import lombok.AllArgsConstructor;
                import lombok.Builder;
                import lombok.Getter;
                import lombok.NoArgsConstructor;

                // POJO puro — sin @Entity, sin Spring, sin JPA
                // Equivalente a tu Domain/Entities/{Module}.php
                @Getter
                @Builder
                @NoArgsConstructor
                @AllArgsConstructor
                public class %s {

                    private Long id;
                    // TODO: agregar los campos del dominio

                    // TODO: agregar lógica de negocio aquí si aplica
                    // Ej: public String getFullName() { return firstName + " " + lastName; }
                }
                """.formatted(pkg, name);
    }

    private String createServiceTemplate(String name, String pkg) {
        return """
                package %s.domain.services;

                import %s.domain.contracts.%sRepositoryPort;
                import %s.domain.contracts.%sServicePort;
                import %s.domain.entities.%s;
                import com.healthcare.shared.exception.BusinessRuleException;
                import lombok.RequiredArgsConstructor;
                import lombok.extern.slf4j.Slf4j;
                import org.springframework.data.domain.Page;
                import org.springframework.data.domain.Pageable;
                import org.springframework.stereotype.Service;
                import org.springframework.transaction.annotation.Transactional;

                // Equivalente a Create{Module}Service.php en Laravel
                // Implementa el ServicePort (contrato)
                @Slf4j
                @Service
                @RequiredArgsConstructor
                public class Create%sService implements %sServicePort {

                    private final %sRepositoryPort repository;

                    @Override
                    @Transactional(readOnly = true)
                    public Page<%s> getAll(Pageable pageable) {
                        return repository.getAll(pageable);
                    }

                    @Override
                    @Transactional(readOnly = true)
                    public %s findById(Long id) {
                        return repository.findById(id)
                                .orElseThrow(() -> new com.healthcare.shared.exception.ResourceNotFoundException("%s", id));
                    }

                    @Override
                    @Transactional
                    public %s create(%s entity) {
                        log.info("Creating %s");
                        // TODO: agregar validaciones de negocio antes de guardar
                        return repository.create(entity);
                    }

                    @Override
                    @Transactional
                    public %s update(Long id, %s entity) {
                        findById(id); // valida que existe
                        // TODO: implementar lógica de actualización
                        return repository.create(entity);
                    }

                    @Override
                    @Transactional
                    public void delete(Long id) {
                        findById(id); // valida que existe
                        // TODO: implementar eliminación
                        log.info("Deleted %s with id: {}", id);
                    }
                }
                """.formatted(
                pkg, pkg, name, pkg, name, pkg, name,
                name, name, name,
                name, name, name,
                name, name, name.toLowerCase(),
                name, name,
                name.toLowerCase()
        );
    }

    private String listServiceTemplate(String name, String pkg) {
        return """
                package %s.domain.services;

                // Equivalente a List{Module}sService.php en Laravel
                // En Spring normalmente consolidamos los servicios en uno solo (Create%sService),
                // pero puedes separar por caso de uso si prefieres este estilo.
                //
                // Si prefieres mantener servicios separados por caso de uso, implementa aquí
                // solo el método getAll() y elimínalo de Create%sService.
                public class List%ssService {
                    // TODO: mover getAll() aquí si prefieres servicios separados por caso de uso
                }
                """.formatted(pkg, name, name, name);
    }

    private String findByIdServiceTemplate(String name, String pkg) {
        return """
                package %s.domain.services;

                // Equivalente a FindById{Module}Service.php en Laravel
                // En Spring normalmente consolidamos los servicios en uno solo (Create%sService),
                // pero puedes separar por caso de uso si prefieres este estilo.
                //
                // Si prefieres mantener servicios separados por caso de uso, implementa aquí
                // solo el método findById() y elimínalo de Create%sService.
                public class FindById%sService {
                    // TODO: mover findById() aquí si prefieres servicios separados por caso de uso
                }
                """.formatted(pkg, name, name, name);
    }

    private String requestTemplate(String name, String pkg) {
        return """
                package %s.http.requests;

                import jakarta.validation.constraints.NotNull;

                // Equivalente a Store{Module}Request extends FormRequest en Laravel
                // En Spring usamos records con anotaciones de Jakarta Validation
                public record Store%sRequest(

                    @NotNull(message = "id is required")
                    Long id

                    // TODO: reemplazar con los campos reales y sus validaciones
                    // Ej:
                    // @NotBlank(message = "name is required")
                    // @Size(min = 2, max = 100)
                    // String name,
                    //
                    // @Email(message = "invalid email format")
                    // String email
                ) {}
                """.formatted(pkg, name);
    }

    private String resourceTemplate(String name, String pkg) {
        return """
                package %s.http.resources;

                import lombok.AllArgsConstructor;
                import lombok.Builder;
                import lombok.Getter;
                import lombok.NoArgsConstructor;

                // Equivalente a {Module}Resource extends JsonResource en Laravel
                // Transforma el dominio en la respuesta JSON que el cliente recibe
                @Getter
                @Builder
                @NoArgsConstructor
                @AllArgsConstructor
                public class %sResource {

                    private Long id;
                    // TODO: agregar los campos que quieres exponer en el response
                    // Ej: private String name;
                    //     private String email;
                    //     private LocalDateTime createdAt;
                }
                """.formatted(pkg, name);
    }

    // Equivalente al ServiceProvider de Laravel
    // En Spring el binding es automático, pero lo generamos como config del módulo
    private String moduleConfigTemplate(String name, String pkg) {
        return """
                package %s;

                // Equivalente a %sServiceProvider en Laravel
                //
                // En Laravel necesitas registrar manualmente el binding:
                //   $this->app->bind(%sRepositoryPort::class, %sRepository::class);
                //
                // En Spring Boot ese binding es AUTOMÁTICO:
                //   @Component en %sRepository es suficiente para que Spring
                //   lo inyecte donde se pida un %sRepositoryPort.
                //
                // Este archivo existe solo si necesitas configuración especial del módulo.
                // Si no necesitas nada extra, puedes eliminarlo.

                import org.springframework.context.annotation.Configuration;

                @Configuration
                public class %sModuleConfig {
                    // Spring resuelve los bindings automáticamente via @Component y @Service.
                    // Agrega aquí @Bean si necesitas instanciación manual o configuración especial.
                }
                """.formatted(pkg, name, name, name, name, name, name);
    }

    // ─── Record auxiliar para los templates (equivalente al array $files en Laravel)
    private record FileTemplate(String path, String content) {}
}