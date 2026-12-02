package esprit.canditature.service;

import esprit.canditature.client.CandidatClient;
import esprit.canditature.client.JobClient;
import esprit.canditature.dto.ApplicationCreateRequest;
import esprit.canditature.dto.CandidateDto;
import esprit.canditature.dto.JobDto;
import esprit.canditature.entity.Application;
import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.repository.ApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private CandidatClient candidatClient;

    @Mock
    private JobClient jobClient;

    @InjectMocks
    private ApplicationService applicationService;

    private void setUpAvailableCandidateAndJob() {
        when(candidatClient.findById(1L))
                .thenReturn(new CandidateDto(1L, "Badia", "Abouhdid", "badia@example.com", null));
        when(jobClient.findById(1L))
                .thenReturn(new JobDto(1L, "Developer", "Build services", true, LocalDate.now()));
    }

    @Test
    void createDefaultsApplicationDateToToday() {
        setUpAvailableCandidateAndJob();
        when(applicationRepository.existsByCandidateIdAndJobId(1L, 1L)).thenReturn(false);
        when(applicationRepository.save(any(Application.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var created = applicationService.create(new ApplicationCreateRequest(1L, 1L, "Interested", null));

        assertEquals(LocalDate.now(), created.applicationDate());
        assertEquals(1L, created.candidateId());
        assertEquals(1L, created.jobId());
    }

    @Test
    void createRejectsDuplicateApplications() {
        setUpAvailableCandidateAndJob();
        when(applicationRepository.existsByCandidateIdAndJobId(1L, 1L)).thenReturn(true);

        assertThrows(ConflictException.class,
                () -> applicationService.create(new ApplicationCreateRequest(1L, 1L, "Interested", null)));

        verify(applicationRepository, never()).save(any(Application.class));
    }

    @Test
    void createRejectsUnavailableJobs() {
        when(candidatClient.findById(1L))
                .thenReturn(new CandidateDto(1L, "Badia", "Abouhdid", "badia@example.com", null));
        when(jobClient.findById(1L))
                .thenReturn(new JobDto(1L, "Developer", "Build services", false, LocalDate.now()));

        assertThrows(ConflictException.class,
                () -> applicationService.create(new ApplicationCreateRequest(1L, 1L, "Interested", null)));

        verify(applicationRepository, never()).save(any(Application.class));
    }

    @Test
    void createRejectsFutureApplicationDates() {
        setUpAvailableCandidateAndJob();
        assertThrows(BadRequestException.class,
                () -> applicationService.create(new ApplicationCreateRequest(
                        1L, 1L, "Interested", LocalDate.now().plusDays(1))));

        verify(applicationRepository, never()).save(any(Application.class));
    }
}
