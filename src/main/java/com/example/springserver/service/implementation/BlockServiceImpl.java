package com.example.springserver.service.implementation;

import com.example.springserver.repository.BlockRepository;
import com.example.springserver.repository.entity.Block;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BlockServiceImpl {

    private final BlockRepository blockRepository;

    public BlockServiceImpl(BlockRepository blockRepository) {
        this.blockRepository = blockRepository;
    }

    @Transactional
    public Block addBlock(String data) {

        Block lastBlock = blockRepository.findTopByOrderByIndexDesc();


        int newIndex = (lastBlock != null) ? lastBlock.getIndex() + 1 : 0;
        String previousHash = (lastBlock != null) ? lastBlock.getHash() : "0";


        Block newBlock = new Block(newIndex, data, previousHash);


        return blockRepository.save(newBlock);
    }

    public List<Block> getAllBlocks() {
        return blockRepository.findAll();
    }

    public boolean isChainValid() {
        List<Block> blocks = blockRepository.findAll()
                .stream()
                .sorted((a, b) -> Integer.compare(a.getIndex(), b.getIndex()))
                .toList();

        for (int i = 1; i < blocks.size(); i++) {
            Block current = blocks.get(i);
            Block previous = blocks.get(i - 1);

            if (!current.getHash().equals(current.calculateHash())) {
                return false;
            }

            if (!current.getPreviousHash().equals(previous.getHash())) {
                return false;
            }
        }

        return true;
    }
}

