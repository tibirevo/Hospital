package org.example.hospital.repository.memory;

import org.example.hospital.model.Room;
import org.example.hospital.repository.InMemoryRepository;
import org.example.hospital.repository.RoomRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryRoomRepository extends InMemoryRepository<Room> implements RoomRepository {}
