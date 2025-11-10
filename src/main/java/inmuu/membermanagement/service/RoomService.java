package inmuu.membermanagement.service;

import inmuu.membermanagement.controller.api.reservation.dto.RoomReservationRequestDTO;
import inmuu.membermanagement.controller.api.reservation.dto.TodayReservationRequestDTO;
import inmuu.membermanagement.controller.web.reservation.dto.RoomDTO;
import inmuu.membermanagement.entity.Room;
import inmuu.membermanagement.entity.RoomReservation;
import inmuu.membermanagement.entity.Staff;
import inmuu.membermanagement.repository.RoomRepository;
import inmuu.membermanagement.repository.RoomReservationRepository;
import inmuu.membermanagement.repository.StaffRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class RoomService {

    private RoomRepository roomRepository;
    private StaffRepository staffRepository;
    private RoomReservationRepository roomReservationRepository;


    // branch에 해당하는 룸 정보 반환
    public List<RoomDTO> getRoomsByBranch(Long branchId) {
        List<Room> rooms = roomRepository.findByBranch_BranchId(branchId);

        return rooms.stream()
                .map(room -> new RoomDTO(
                        room.getRoomId(),
                        room.getRoomName(),
                        room.getFloor(),
                        room.getPurpose(),
                        room.getRoomDetail()
                ))
                .collect(Collectors.toList());
    }

    //시간별 레슨방 예약
    @Transactional
    public void reserveRoomSlots(Long roomId, Long staffId, List<RoomReservationRequestDTO.ReservationSlot> slots) {

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("해당 방을 찾을 수 없습니다."));
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> new IllegalArgumentException("해당 강사를 찾을 수 없습니다."));

        // 예약 대상 날짜 추출
        List<LocalDate> dates = slots.stream()
                .map(RoomReservationRequestDTO.ReservationSlot::getReservedDate)
                .distinct()
                .toList();

        // 예약 대상 전체 시간 미리 조회
        // 예약 요청한 날짜 전체에 대해 이미 예약된 시간들을 한 번에 미리 가져와서 중복 여부를 효율적으로 검사하려는 목적
        List<RoomReservation> existing = roomReservationRepository
                .findByRoomAndReservedDateIn(room, dates);

        Set<String> existingKeys = existing.stream()
                .map(r -> r.getReservedDate() + "_" + r.getStartTime())
                .collect(Collectors.toSet());

        List<RoomReservation> toSave = new ArrayList<>();

        for (RoomReservationRequestDTO.ReservationSlot slot : slots) {
            LocalTime start = LocalTime.parse(slot.getStartTime());
            LocalTime end = start.plusMinutes(30);
            String key = slot.getReservedDate() + "_" + start;

            if (existingKeys.contains(key)) {
                throw new IllegalStateException("이미 예약된 시간: " + slot.getReservedDate() + " " + slot.getStartTime());
            }

            toSave.add(RoomReservation.builder()
                    .room(room)
                    .staff(staff)
                    .reservedDate(slot.getReservedDate())
                    .startTime(start)
                    .endTime(end)
                    .build());
        }

        roomReservationRepository.saveAll(toSave);
    }




}
