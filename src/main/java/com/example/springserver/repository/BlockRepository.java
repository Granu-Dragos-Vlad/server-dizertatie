package com.example.springserver.repository;

import com.example.springserver.repository.entity.Block;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlockRepository extends JpaRepository<Block, Long> {

    Block findTopByOrderByIndexDesc();
}

