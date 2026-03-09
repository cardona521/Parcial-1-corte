# Architecture Decision Record: Mejoras Arquitectónicas en Backend de Iglesia Admin

**Título:** Implementación de Patrones de Diseño y Principios SOLID en Backend de Iglesia Admin

**Estado:** Implementado

**Fecha de implementación:** Marzo 2024

## Contexto

El proyecto es **Spring Boot  un backend desarrollado en3.2.3** con **Java 17**, utilizando **PostgreSQL** como base de datos relacional. Emplea **Spring Data JPA** para el acceso a datos, **Spring Security** con autenticación JWT, y una arquitectura RESTful básica.

**Tecnologías utilizadas:**
- Spring Boot Starter Web, Security, Data JPA, Validation
- JJWT para tokens JWT
- PostgreSQL driver
- Maven para gestión de dependencias
- Spring AOP para aspectos

**Estructura General del Proyecto:**


Proyecto
│
├── backend
│ ├── src/main/java
│ ├── src/main/resources
│ ├── pom.xml
│ └── Dockerfile
│
├── frontend
│ ├── src/app
│ ├── assets
│ ├── index.html
│ ├── main.ts
│ ├── styles.scss
│ ├── package.json
│ └── nginx.conf

**Diagrama MER:**

![Diagrama MER](diagrama.png)

---

## Decisiones (10 en total)

### 1. Introducir Capa de Servicio (Service Layer) - SRP

**Patrón/Principio:** Single Responsibility Principle (SRP)

**Dónde:** Crear `PersonService.java` en `src/main/java/com/iglesia/`

**Por qué mejora la arquitectura:** Separa la lógica de negocio de los controladores, facilitando pruebas unitarias y reutilización de código. Los controladores ahora solo manejan HTTP, mientras que los servicios contienen la lógica de negocio.

---

### 2. Patrón Builder para Entidades - OCP/Encapsulación

**Patrón/Principio:** Open/Closed Principle (OCP) + Encapsulación

**Dónde:** Agregar clase `Builder` estática dentro de `Person.java`

**Por qué mejora la arquitectura:** Permite la construcción fluida de objetos sin exponer setters públicos, mejorando la encapsulación y haciendo el código más legible y mantenible.

---

### 3. Patrón Factory para Creación de Objetos - SRP

**Patrón/Principio:** Single Responsibility Principle (SRP)

**Dónde:** Crear `PersonFactory.java` en `src/main/java/com/iglesia/`

**Por qué mejora la arquitectura:** Centraliza la creación de objetos complejos, reduciendo el acoplamiento y facilitando cambios futuros en la construcción de objetos.

---

### 4. AOP para Logging Centralizado - SRP

**Patrón/Principio:** Single Responsibility Principle (SRP)

**Dónde:** Crear `LoggingAspect.java` en `src/main/java/com/iglesia/`

**Por qué mejora la arquitectura:** Separa concerns transversales (logging) del código de negocio, eliminando código duplicado y mejorando la mantenibilidad.

---

### 5. Pruebas Funcionales (Integración) - SRP en Testing

**Patrón/Principio:** Single Responsibility Principle (SRP)

**Dónde:** Crear `PersonControllerTest.java` en `src/test/java/com/iglesia/`

**Por qué mejora la arquitectura:** Garantiza la funcionalidad de los endpoints, detecta regresiones y mejora la confianza en el código.

---

### 6. Validación con Bean Validation en DTOs - SRP

**Patrón/Principio:** Single Responsibility Principle (SRP)

**Dónde:** Anotaciones `@Valid` en controladores y `@NotBlank` en entidades

**Por qué mejora la arquitectura:** Centraliza la validación, evita código repetitivo y mejora la robustez de la aplicación.

---

### 7. Patrón Strategy para Procesamiento de Pagos - OCP/DIP

**Patrón/Principio:** Open/Closed Principle (OCP) + Dependency Inversion Principle (DIP)

**Dónde:** Crear interfaz `PaymentStrategy` e implementaciones para diferentes tipos de pago

**Por qué mejora la arquitectura:** Permite agregar nuevos métodos de pago sin modificar el código existente, siguiendo OCP.

---

### 8. Patrón Repository con Métodos Personalizados - DIP

**Patrón/Principio:** Dependency Inversion Principle (DIP)

**Dónde:** Extender `PersonRepository.java` con queries personalizadas

**Por qué mejora la arquitectura:** Abstrae el acceso a datos, mejora la testabilidad con mocks y permite consultas específicas.

---

### 9. DTOs Consistentes para Todas las Entidades - Encapsulación

**Patrón/Principio:** Encapsulación

**Dónde:** Definir records para request/response en todos los controladores

**Por qué mejora la arquitectura:** Protege el dominio interno, facilita la evolución de la API sin afectar las entidades.

---

### 10. Inyección de Dependencias con Interfaces - DIP

**Patrón/Principio:** Dependency Inversion Principle (DIP)

**Dónde:** Crear interfaces para servicios e inyectar en controladores

**Por qué mejora la arquitectura:** Mejora la testabilidad y permite intercambiar implementaciones sin cambiar el código cliente.

---

## Cambios Implementados (5 de los 10)

### Implementación 1: Capa de Servicio (PersonService)

**Archivo modificado/creado:** `src/main/java/com/iglesia/PersonService.java`

**Antes:**
```java
// En PersonController - lógica de negocio mezclada con HTTP
@PostMapping
public Person create(@RequestBody Person request) {
    Person person = new Person();
    person.setFirstName(request.getFirstName());
    // ... más asignaciones
    return personRepository.save(person);
}
```

**Después:**
```java
@Service
public class PersonService {
    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public Person createPerson(Person request, Church church) {
        Person person = new Person();
        person.setFirstName(request.getFirstName());
        // ... lógica de negocio encapsulada
        return personRepository.save(person);
    }
}
```

**Evidencia de pruebas:** Los tests en `PersonControllerTest.java` verifican que el servicio funciona correctamente a través de los endpoints.

---

### Implementación 2: Patrón Builder

**Archivo modificado:** `src/main/java/com/iglesia/Person.java`

**Antes:**
```java
Person person = new Person();
person.setFirstName("Juan");
person.setLastName("Perez");
person.setDocument("12345678");
person.setPhone("+5911234567");
person.setEmail("juan@test.com");
person.setChurch(church);
```

**Después:**
```java
Person person = Person.builder()
        .firstName("Juan")
        .lastName("Perez")
        .document("12345678")
        .phone("+5911234567")
        .email("juan@test.com")
        .church(church)
        .build();
```

**Evidencia de pruebas:** `PersonControllerTest.java` utiliza el Builder en el test `testCreatePerson()`:
```java
Person person = Person.builder()
        .firstName("Juan")
        .lastName("Perez")
        .document("12345678")
        .phone("+5911234567")
        .email("juan@test.com")
        .church(church)
        .build();
```

---

### Implementación 3: Patrón Factory (PersonFactory)

**Archivo creado:** `src/main/java/com/iglesia/PersonFactory.java`

**Código implementado:**
```java
public class PersonFactory {
    private PersonFactory() {
        // Constructor privado para evitar instanciación
    }

    public static Person createPerson(String firstName, String lastName, Church church) {
        return Person.builder()
                .firstName(firstName)
                .lastName(lastName)
                .church(church)
                .build();
    }

    public static Person createPerson(String firstName, String lastName, String document,
            String phone, String email, Church church) {
        return Person.builder()
                .firstName(firstName)
                .lastName(lastName)
                .document(document)
                .phone(phone)
                .email(email)
                .church(church)
                .build();
    }
}
```

**Evidencia de pruebas:** La factory puede ser probada unitariamente creando personas sin depender del contexto de Spring.

---

### Implementación 4: Logging con AOP (LoggingAspect)

**Archivo creado:** `src/main/java/com/iglesia/LoggingAspect.java`

**Código implementado:**
```java
@Aspect
@Component
public class LoggingAspect {

    @Before("execution(* com.iglesia.PersonController.*(..))")
    public void logBefore(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        logger.info("[AOP] Antes de ejecutar: {}()", methodName);
    }

    @AfterReturning(pointcut = "execution(* com.iglesia.PersonController.*(..))", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        logger.info("[AOP] Después de ejecutar: {}()", methodName);
    }
}
```

**Evidencia de pruebas:** Al ejecutar los tests, los logs AOP muestran automáticamente las trazas de entrada y salida de los métodos del controlador.

---

### Implementación 5: Pruebas de Integración (PersonControllerTest)

**Archivo creado:** `src/test/java/com/iglesia/PersonControllerTest.java`

**Tests implementados:**

```java
@SpringBootTest
@AutoConfigureMockMvc
public class PersonControllerTest {

    @Test
    public void testCreatePerson() throws Exception {
        // Crea persona y verifica respuesta 200 OK
        mockMvc.perform(post("/api/people")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(person)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Juan"));
    }

    @Test
    public void testListPersons() throws Exception {
        // Verifica que el endpoint retorna un array
        mockMvc.perform(get("/api/people"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    public void testCreatePersonWithoutName() throws Exception {
        // Verifica validación con @NotBlank
        mockMvc.perform(post("/api/people")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }
}
```

**Evidencia de pruebas funcionales:** Los tests pasan exitosamente (evidencia en `target/surefire-reports/`).

---

## Consecuencias

### Impacto Positivo

- **Mayor mantenibilidad:** La separación clara de responsabilidades facilita el mantenimiento del código.
- **Testabilidad mejorada:** La capa de servicio permite pruebas unitarias aisladas.
- **Reutilización de código:** Los servicios pueden ser reutilizados por diferentes controladores.
- **Debugging mejorado:** El logging AOP proporciona trazabilidad automática.
- **Calidad del código:** Los patrones Builder y Factory mejoran la legibilidad.
- **Detección de errores:** Las pruebas de integración detectan regresiones tempranamente.

### Posibles Trade-offs

- **Aumento de complejidad inicial:** Más archivos y capas requieren mayor comprensión inicial.
- **Más líneas de código:** La separación de responsabilidades aumenta el número de archivos.
- **Curva de aprendizaje:** Los desarrolladores deben entender los patrones de diseño.
- **Overhead de rendimiento:** Las capas adicionales pueden轻微 (ligeramente) afectar el rendimiento (mitigable con optimización).
- **Riesgo de over-engineering:** Para proyectos pequeños, algunos patrones pueden ser excesivos.

---

## Archivos Modificados/Creados

| Archivo | Tipo | Descripción |
|---------|------|--------------|
| `PersonService.java` | Nuevo | Capa de servicio para lógica de negocio |
| `Person.java` | Modificado | Agregado patrón Builder |
| `PersonFactory.java` | Nuevo | Factory para creación de personas |
| `LoggingAspect.java` | Nuevo | Aspecto AOP para logging |
| `PersonControllerTest.java` | Nuevo | Tests de integración |
| `PersonController.java` | Modificado | Ahora usa PersonService |

---

## Conclusión

Se implementaron exitosamente 5 de las 10 decisiones arquitectónicas planificadas, mejorando significativamente la adherencia a los principios SOLID. Los cambios proporcionan una base sólida para el desarrollo futuro del proyecto, con mayor testabilidad, mantenibilidad y separación de responsabilidades.

