package com.openclassrooms.etudiant.service;

import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.entities.Visite;
import com.openclassrooms.etudiant.repository.VisiteRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;


import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


import java.util.Date;


@ExtendWith(SpringExtension.class)
public class VisiteServiceTest {
	private static final Date IN = new Date();
	private static final Date OUT = new Date();
	private static final Student STUDENT = new Student();
	
	@Mock
	private VisiteRepository visiteRepository;
	
    @InjectMocks
    private VisiteService visiteService;
	
	@Test
	public void test_create_new_visite() {
		Visite visite = new Visite();
		visite.setIn(IN);
		visite.setOut(OUT);
		visite.setStudent(STUDENT);
		when(visiteRepository.save(any())).thenReturn(null);
	    String code = visiteService.createVisite(IN, OUT, STUDENT);
	    assertThat(code).isEqualTo("200");
	}
	
	@Test
	public void test_delete_visite() {
	    String code = visiteService.deleteAllVisitesByStudent(new Student());
	    assertThat(code).isEqualTo("200");
	}
	
	

}
