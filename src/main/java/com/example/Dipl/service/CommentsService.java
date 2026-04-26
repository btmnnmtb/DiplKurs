package com.example.Dipl.service;
import com.example.Dipl.Config.Audit;
import com.example.Dipl.Config.AuditAction;
import com.example.Dipl.DTOModel.CreateReviewDto;
import com.example.Dipl.DTOModel.ReviewResponseDto;
import com.example.Dipl.model.PsyReview;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.PsyReviewRepository;
import com.example.Dipl.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentsService {
    private final PsyReviewRepository psyReviewRepository;
    private final UsersRepository usersRepository;
    @Audit(action = AuditAction.CREATE)
    @Transactional
    public PsyReview saveOrUpdate(Integer authorId, CreateReviewDto dto) {

        Users author = usersRepository.findById(authorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        Users psychologist = usersRepository.findById(dto.psyUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        PsyReview review = psyReviewRepository
                .findByAuthorAndPsychologist(author, psychologist)
                .orElseGet(PsyReview::new);

        review.setAuthor(author);
        review.setPsychologist(psychologist);
        review.setRating(dto.rating());
        review.setUserComment(dto.userComment());

        return psyReviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public List<ReviewResponseDto> getReviewsForPsychologist(Integer psyId, Integer myId) {
        Users psychologist = usersRepository.findById(psyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        return psyReviewRepository.findByPsychologistOrderByCreatedAtDesc(psychologist)
                .stream()
                .map(r -> new ReviewResponseDto(
                        r.getIdReview(),
                        r.getAuthor().getSurname() + " " + r.getAuthor().getName()
                                + (r.getAuthor().getMidlename() != null ? " " + r.getAuthor().getMidlename() : ""),
                        r.getRating(),
                        r.getUserComment(),
                        myId != null && r.getAuthor().getId().equals(myId)
                ))
                .toList();
    }
    @Audit(action = AuditAction.DELETE)
    @Transactional
    public void deleteMy(Integer authorId, Integer psyId) {
        Users author = usersRepository.findById(authorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Users psychologist = usersRepository.findById(psyId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        psyReviewRepository.deleteByAuthorAndPsychologist(author, psychologist);
    }
    @Audit(action = AuditAction.DELETE)
    @Transactional
    public void deleteById(Integer reviewId, Integer authorId) {
        PsyReview r = psyReviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (!r.getAuthor().getId().equals(authorId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нельзя удалить чужой отзыв");
        }
        psyReviewRepository.delete(r);
    }
}