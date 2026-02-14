package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.CreateReviewDto;
import com.example.Dipl.DTOModel.ReviewResponseDto;
import com.example.Dipl.model.Users;
import com.example.Dipl.repository.UsersRepository;
import com.example.Dipl.service.CommentsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class CommentsController {

    private final CommentsService commentsService;
    private final UsersRepository usersRepository;

    @PostMapping("/reviews")
    public void saveReview(@RequestBody CreateReviewDto dto, Authentication authentication) {
        Users me = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        commentsService.saveOrUpdate(me.getId(), dto);
    }

    @GetMapping("/psychologists/{psyId}/reviews")
    public List<ReviewResponseDto> getReviews(@PathVariable Integer psyId, Authentication authentication) {
        Integer myId = null;
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {
            myId = usersRepository.findByEmail(authentication.getName())
                    .map(Users::getId)
                    .orElse(null);
        }
        return commentsService.getReviewsForPsychologist(psyId, myId);
    }

    @DeleteMapping("/psychologists/{psyId}/reviews/my")
    public void deleteMy(@PathVariable Integer psyId, Authentication authentication) {
        Users me = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        commentsService.deleteMy(me.getId(), psyId);
    }

    @DeleteMapping("/reviews/{id}")
    public void deleteById(@PathVariable Integer id, Authentication authentication) {
        Users me = usersRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        commentsService.deleteById(id, me.getId());
    }
}
