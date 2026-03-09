package com.iglesia;

/**
 * Factory para crear instancias de Person usando el patrón Builder.
 * Proporciona métodos estáticos para facilitar la construcción de objetos Person.
 */
public class PersonFactory {

    private PersonFactory() {
        // Constructor privado para evitar instanciación
    }

    /**
     * Crea una nueva persona con los datos básicos.
     * 
     * @param firstName nombre de la persona
     * @param lastName  apellido de la persona
     * @param church    iglesia asociada
     * @return nueva instancia de Person
     */
    public static Person createPerson(String firstName, String lastName, Church church) {
        return Person.builder()
                .firstName(firstName)
                .lastName(lastName)
                .church(church)
                .build();
    }

    /**
     * Crea una nueva persona con todos los datos.
     * 
     * @param firstName nombre de la persona
     * @param lastName  apellido de la persona
     * @param document  documento de identidad
     * @param phone     teléfono
     * @param email     correo electrónico
     * @param church    iglesia asociada
     * @return nueva instancia de Person
     */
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

