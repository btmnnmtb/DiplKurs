package com.example.Dipl.ApiController;

import com.example.Dipl.DTOModel.LocationDto;
import com.example.Dipl.DTOModel.SlotDto;
import com.example.Dipl.model.Locations;
import com.example.Dipl.model.ScheduleSlots;
import com.example.Dipl.repository.PsyProfileLocationRepository;
import com.example.Dipl.repository.ScheduleSlotsRepository;
import com.example.Dipl.repository.StatusRegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/booking")
public class BookingApiController {

    private final PsyProfileLocationRepository pplRepo;
    private final ScheduleSlotsRepository slotsRepo;

    @GetMapping("/psychologists/{psyId}/locations")
    public List<LocationDto> locations(@PathVariable Integer psyId){
        return pplRepo.findAllByIdPsyUserId(psyId).stream()
                .map(x -> new LocationDto(x.getLocation().getId(), x.getLocation().getName()))
                .toList();
    }

    @GetMapping("/psychologists/{psyId}/slots")
    public List<SlotDto> slots(
            @PathVariable Integer psyId,
            @RequestParam Integer locationId
    ){
        // проверим, что психолог принимает в этой локации
        if(!pplRepo.existsByIdPsyUserIdAndIdLocationId(psyId, locationId)){
            return List.of();
        }

        var now = OffsetDateTime.now();

        return slotsRepo.findFreeFutureSlots(psyId, "Свободен", now).stream()
                .map(s -> new SlotDto(s.getId(), formatSlotLabel(s)))
                .toList();
    }

    private String formatSlotLabel(ScheduleSlots s){
        ZoneId msk = ZoneId.of("Europe/Moscow");

        var start = s.getStartAt().atZoneSameInstant(msk);
        var end   = s.getEndAt().atZoneSameInstant(msk);

        String date = String.format("%02d.%02d.%04d",
                start.getDayOfMonth(), start.getMonthValue(), start.getYear());
        String t1 = String.format("%02d:%02d", start.getHour(), start.getMinute());
        String t2 = String.format("%02d:%02d", end.getHour(), end.getMinute());

        return date + " " + t1 + "–" + t2;
    }
}
