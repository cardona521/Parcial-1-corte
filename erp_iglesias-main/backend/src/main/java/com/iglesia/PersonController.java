package com.iglesia;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/people")
public class PersonController {
    private static final Logger logger = LoggerFactory.getLogger(PersonController.class);
    private final PersonService personService;
    private final ChurchRepository churchRepository;

    public PersonController(PersonService personService, ChurchRepository churchRepository) {
        this.personService = personService;
        this.churchRepository = churchRepository;
    }

    @PostMapping
    public Person create(@Valid @RequestBody Person request) {
        logger.info("Creating person: {}", request.getFirstName() + " " + request.getLastName());
        Church church = churchRepository.findAll().stream().findFirst().orElseThrow();
        return personService.createPerson(request, church);
    }

    @GetMapping
    public List<Person> list() {
        logger.info("Listing all persons");
        Church church = churchRepository.findAll().stream().findFirst().orElseThrow();
        return personService.getAllPersons(church);
    }
}
