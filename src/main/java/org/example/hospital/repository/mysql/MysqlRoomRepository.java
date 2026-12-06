package org.example.hospital.repository.mysql;

import org.example.hospital.model.Room;
import org.example.hospital.repository.MysqlRepository;
import org.example.hospital.repository.RoomRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("sqlserver")
public class MysqlRoomRepository extends MysqlRepository<Room> implements RoomRepository {
    public MysqlRoomRepository(JpaRoomRepository jpaRepository) { super(jpaRepository); }
}
