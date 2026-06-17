package com.casdore.people_crud.biz.service;

import com.casdore.people_crud.biz.model.Person;
import com.casdore.people_crud.data.FileStorageRepository;
import com.casdore.people_crud.data.PersonRepository;
import com.casdore.people_crud.exception.StorageException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Optional;
import java.util.Set;
import java.util.zip.ZipInputStream;

@Service
public class PersonService {
    private final PersonRepository personRepository;
    private final FileStorageRepository fileStorageRepository;

    public PersonService(PersonRepository personRepository, FileStorageRepository fileStorageRepository) {
        this.personRepository = personRepository;
        this.fileStorageRepository = fileStorageRepository;
    }

    public Person save(Person person, InputStream photoStream) {
        Person savedPerson = personRepository.save(person);
        if ( !person.getPhotoFilename().isBlank()) {
            fileStorageRepository.save(person.getPhotoFilename(), photoStream);
        }
        return savedPerson;
    }

    public Optional<Person> findById(Long Long) {
        return personRepository.findById(Long);
    }

    public Iterable<Person> findAll() {
        return personRepository.findAll();
    }

    public Page<Person> findAll(Pageable pageable) {
        return personRepository.findAll(pageable);
    }

    public void deleteAllById(Iterable<Long> ids) {
        Set<String> filenames = personRepository.findFilenameByIds(ids);
        personRepository.deleteAllById(ids);
        fileStorageRepository.deleteAllByName(filenames);
    }

    public void importCSV(InputStream csvFileStream) {
        try {
            ZipInputStream zipInputStream = new ZipInputStream(csvFileStream);
            zipInputStream.getNextEntry();
            InputStreamReader inputStreamReader = new InputStreamReader(zipInputStream);
            BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
            bufferedReader.lines()
                    .skip(1)
                    .limit(20)
                    .map(Person::parse)
                    .forEach(personRepository::save);
        } catch (IOException e) {
            e.printStackTrace();
            throw new StorageException(e);
        }
    }
}
