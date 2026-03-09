package com.iglesia;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class PersonService {
    private final PersonRepository personRepository;

    public PersonService(PersonRepository personRepository) {
        this.personRepository = personRepository;
    }

    public Person createPerson(Person request, Church church) {
        Person person = new Person();
        person.setFirstName(request.getFirstName());
        person.setLastName(request.getLastName());
        person.setDocument(request.getDocument());
        person.setPhone(request.getPhone());
        person.setEmail(request.getEmail());
        person.setChurch(church);
        return personRepository.save(person);
    }

    public List<Person> getAllPersons(Church church) {
        return personRepository.findAllByChurchId(church.getId());
    }
}
