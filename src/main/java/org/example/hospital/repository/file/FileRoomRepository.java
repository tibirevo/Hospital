package org.example.hospital.repository.file;

import org.example.hospital.model.Room;
import org.example.hospital.repository.InFileRepository;
import org.example.hospital.repository.RoomRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class FileRoomRepository extends InFileRepository<Room> implements RoomRepository {
    public FileRoomRepository() { super("room.json", Room.class); }
}
