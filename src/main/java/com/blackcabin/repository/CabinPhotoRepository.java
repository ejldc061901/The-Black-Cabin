package com.blackcabin.repository;

import com.blackcabin.domain.entity.CabinPhoto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CabinPhotoRepository extends JpaRepository<CabinPhoto, Long> {

    List<CabinPhoto> findAllByOrderByCreatedAtDesc();
}
