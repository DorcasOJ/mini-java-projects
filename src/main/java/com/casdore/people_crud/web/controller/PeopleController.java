package com.casdore.people_crud.web.controller;

import com.casdore.people_crud.biz.model.Person;
import com.casdore.people_crud.biz.service.PersonService;
import com.casdore.people_crud.data.FileStorageRepository;
import com.casdore.people_crud.exception.StorageException;
import jakarta.validation.Valid;
import lombok.extern.log4j.Log4j2;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.swing.text.html.Option;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/people")
@Log4j2
public class PeopleController {

    public static final String DISPO = """
            attachment; filename="%s"
            """;
    private final PersonService personService;
    private final FileStorageRepository storageRepository;

    public PeopleController(PersonService personService, FileStorageRepository storageRepository) {
        this.personService = personService;
        this.storageRepository = storageRepository;
    }


    @ModelAttribute("people")
    public Page<Person> getPeople(@PageableDefault(size=10) Pageable page) {
        return personService.findAll(page);
    }

    @GetMapping("/images/{resource}")
    public ResponseEntity<Resource> getResource(@PathVariable String resource) {
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        String.format(DISPO, resource)
                )
                .body(storageRepository.findByName(resource));
    }

    @GetMapping
    public String showPeoplePage() {
        return "people";
    }


    @ModelAttribute("person")
    public Person getPerson() {
        return new Person();
    }

    @PostMapping
    public String savePerson(Model model, @Valid Person person, Errors errors, @RequestParam("photoFilename") MultipartFile photoFile) {
        log.info(person);
        log.info("Filename: {}", photoFile.getOriginalFilename());
        log.info("Filesize: {}", photoFile.getSize());
        log.info("Errors: {}", errors );
        if(! errors.hasErrors()) {
            try {
                personService.save(person, photoFile.getInputStream());
                return "redirect:people";
            } catch (IOException e) {
//                e.printStackTrace();
//                throw new StorageException(e);
                model.addAttribute("errorMsg", "System is currently unable to accept photo files at this time");
                return "people";
            }

        }
        return "people";
    }

    @PostMapping(params = "action=edit")
    public String editPerson(@RequestParam Optional<List<Long>> selections, Model model) {
        log.info(selections);
        if(selections.isPresent()) {
            Optional<Person> person = personService.findById(selections.get().get(0));
            model.addAttribute("person", person);
        }
        return "people";
    }

    @PostMapping(params = "action=delete")
    public String deletePeople(@RequestParam Optional<List<Long>> selections) {
        log.info(selections);
        selections.ifPresent(longs -> personService.deleteAllById(selections.get()));
        return "redirect:people";
    }

    @PostMapping(params = "action=import")
    public String importCSV(@RequestParam() MultipartFile csvFile) {
        log.info("File name: {}", csvFile.getOriginalFilename());
        log.info("File size: {}", csvFile.getSize());
        try {
            personService.importCSV(csvFile.getInputStream());
        } catch (IOException e) {
            e.printStackTrace();
            throw new StorageException(e);
        }
        return "redirect:people";
    }
}
