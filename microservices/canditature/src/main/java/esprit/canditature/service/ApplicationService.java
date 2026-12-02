package esprit.canditature.service;

import esprit.canditature.client.CandidatClient;
import esprit.canditature.client.JobClient;
import esprit.canditature.dto.ApplicationCreateRequest;
import esprit.canditature.dto.ApplicationDetailsResponse;
import esprit.canditature.dto.ApplicationResponse;
import esprit.canditature.dto.ApplicationUpdateRequest;
import esprit.canditature.dto.CandidateDto;
import esprit.canditature.dto.JobDto;
import esprit.canditature.entity.Application;
import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.repository.ApplicationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository applicationRepository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.applicationRepository = applicationRepository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    public List<ApplicationResponse> findAll(Long candidateId, Long jobId) {
        List<Application> applications;
        if (candidateId != null && jobId != null) {
            applications = applicationRepository.findAllByCandidateIdAndJobId(candidateId, jobId);
        } else if (candidateId != null) {
            applications = applicationRepository.findAllByCandidateId(candidateId);
        } else if (jobId != null) {
            applications = applicationRepository.findAllByJobId(jobId);
        } else {
            applications = applicationRepository.findAll();
        }
        return applications.stream().map(this::toResponse).toList();
    }

    public ApplicationDetailsResponse findById(Long id) {
        Application application = getApplication(id);
        CandidateDto candidate = candidatClient.findById(application.getCandidateId());
        JobDto job = jobClient.findById(application.getJobId());
        return new ApplicationDetailsResponse(
                application.getId(),
                application.getCandidateId(),
                application.getJobId(),
                application.getMotivation(),
                application.getApplicationDate(),
                candidate,
                job
        );
    }

    public ApplicationResponse create(ApplicationCreateRequest request) {
        candidatClient.findById(request.candidateId());
        JobDto job = jobClient.findById(request.jobId());
        if (!job.available()) {
            throw new ConflictException("The job is not available");
        }
        if (applicationRepository.existsByCandidateIdAndJobId(request.candidateId(), request.jobId())) {
            throw new ConflictException("The candidate has already applied for this job");
        }

        LocalDate applicationDate = request.applicationDate() == null ? LocalDate.now() : request.applicationDate();
        if (applicationDate.isAfter(LocalDate.now())) {
            throw new BadRequestException("applicationDate cannot be in the future");
        }

        Application application = new Application(
                request.candidateId(),
                request.jobId(),
                request.motivation(),
                applicationDate
        );
        return toResponse(applicationRepository.save(application));
    }

    public ApplicationResponse update(Long id, ApplicationUpdateRequest request) {
        if (request.motivation() == null && request.applicationDate() == null) {
            throw new BadRequestException("At least one of motivation or applicationDate must be provided");
        }
        Application application = getApplication(id);
        if (request.motivation() != null) {
            application.setMotivation(request.motivation());
        }
        if (request.applicationDate() != null) {
            if (request.applicationDate().isAfter(LocalDate.now())) {
                throw new BadRequestException("applicationDate cannot be in the future");
            }
            application.setApplicationDate(request.applicationDate());
        }
        return toResponse(applicationRepository.save(application));
    }

    public void delete(Long id) {
        applicationRepository.delete(getApplication(id));
    }

    private Application getApplication(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application " + id + " was not found"));
    }

    private ApplicationResponse toResponse(Application application) {
        return new ApplicationResponse(
                application.getId(),
                application.getCandidateId(),
                application.getJobId(),
                application.getMotivation(),
                application.getApplicationDate()
        );
    }
}
