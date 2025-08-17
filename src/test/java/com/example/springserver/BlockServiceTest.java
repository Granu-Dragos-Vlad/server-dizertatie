package com.example.springserver;

import com.example.springserver.repository.BlockRepository;
import com.example.springserver.repository.entity.Block;
import com.example.springserver.service.implementation.BlockServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class BlockServiceTest {

    @Mock
    private BlockRepository blockRepository;

    @InjectMocks
    private BlockServiceImpl blockService;

    private Block genesisBlock;
    private Block secondBlock;

    @BeforeEach
    void setup() {
        genesisBlock = new Block(0, "Genesis", "0");
        secondBlock = new Block(1, "Second", genesisBlock.getHash());
    }

    @Test
    void addBlock_withExistingBlock_savesNewBlock() {
        when(blockRepository.findTopByOrderByIndexDesc()).thenReturn(genesisBlock);
        when(blockRepository.save(any(Block.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Block newBlock = blockService.addBlock("New Data");

        assertNotNull(newBlock);
        assertEquals(1, newBlock.getIndex());
        assertEquals(genesisBlock.getHash(), newBlock.getPreviousHash());
    }

    @Test
    void addBlock_withNoExistingBlock_createsGenesis() {
        when(blockRepository.findTopByOrderByIndexDesc()).thenReturn(null);
        when(blockRepository.save(any(Block.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Block block = blockService.addBlock("Genesis Block");

        assertEquals(0, block.getIndex());
        assertEquals("0", block.getPreviousHash());
    }

    @Test
    void getAllBlocks_returnsBlockList() {
        List<Block> blocks = List.of(genesisBlock, secondBlock);
        when(blockRepository.findAll()).thenReturn(blocks);

        List<Block> result = blockService.getAllBlocks();

        assertEquals(2, result.size());
        assertEquals("Second", result.get(1).getData());
    }

    @Test
    void isChainValid_validChain_returnsTrue() {
        Block b1 = new Block(0, "A", "0");
        Block b2 = new Block(1, "B", b1.getHash());
        Block b3 = new Block(2, "C", b2.getHash());

        List<Block> chain = List.of(b3, b1, b2); // out of order to test sorting
        when(blockRepository.findAll()).thenReturn(chain);

        boolean result = blockService.isChainValid();

        assertTrue(result);
    }

    @Test
    void isChainValid_invalidHash_returnsFalse() {
        Block b1 = new Block(0, "A", "0");
        Block b2 = new Block(1, "B", b1.getHash());
        b2.setHash("tamperedHash");

        List<Block> chain = List.of(b1, b2);
        when(blockRepository.findAll()).thenReturn(chain);

        boolean result = blockService.isChainValid();

        assertFalse(result);
    }

    @Test
    void isChainValid_invalidPreviousHash_returnsFalse() {
        Block b1 = new Block(0, "A", "0");
        Block b2 = new Block(1, "B", "wrongPreviousHash");

        List<Block> chain = List.of(b1, b2);
        when(blockRepository.findAll()).thenReturn(chain);

        boolean result = blockService.isChainValid();

        assertFalse(result);
    }
}
