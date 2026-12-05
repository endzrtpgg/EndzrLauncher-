//! Small, deterministic voxel-world core for the native Endzr prototype.
//! This is original engine code; it does not contain Minecraft source or assets.

pub const CHUNK_SIZE: usize = 16;
pub const WORLD_HEIGHT: usize = 64;
pub const SEA_LEVEL: usize = 24;

#[derive(Clone, Copy, Debug, PartialEq, Eq)]
#[repr(u8)]
pub enum Block {
    Air = 0,
    Grass = 1,
    Dirt = 2,
    Stone = 3,
    Water = 4,
}

#[derive(Clone, Debug)]
pub struct Chunk {
    blocks: Vec<u8>,
    heights: [u8; CHUNK_SIZE * CHUNK_SIZE],
}

impl Chunk {
    /// Generate one 16x64x16 chunk. The same seed and coordinates always
    /// produce exactly the same terrain.
    pub fn generate(seed: u64, chunk_x: i32, chunk_z: i32) -> Self {
        let mut blocks = vec![Block::Air as u8; CHUNK_SIZE * WORLD_HEIGHT * CHUNK_SIZE];
        let mut heights = [0_u8; CHUNK_SIZE * CHUNK_SIZE];

        for z in 0..CHUNK_SIZE {
            for x in 0..CHUNK_SIZE {
                let world_x = chunk_x.wrapping_mul(CHUNK_SIZE as i32).wrapping_add(x as i32);
                let world_z = chunk_z.wrapping_mul(CHUNK_SIZE as i32).wrapping_add(z as i32);
                let height = terrain_height(seed, world_x, world_z);
                heights[z * CHUNK_SIZE + x] = height as u8;

                for y in 0..=height {
                    let block = if y == height {
                        Block::Grass
                    } else if y + 3 >= height {
                        Block::Dirt
                    } else {
                        Block::Stone
                    };
                    let index = index(x, y, z);
                    blocks[index] = block as u8;
                }

                for y in (height + 1)..=SEA_LEVEL {
                    let index = index(x, y, z);
                    blocks[index] = Block::Water as u8;
                }
            }
        }

        Self { blocks, heights }
    }

    /// Returns None for coordinates outside this chunk.
    pub fn block_at(&self, x: usize, y: usize, z: usize) -> Option<Block> {
        if x >= CHUNK_SIZE || y >= WORLD_HEIGHT || z >= CHUNK_SIZE {
            return None;
        }
        Some(match self.blocks[index(x, y, z)] {
            1 => Block::Grass,
            2 => Block::Dirt,
            3 => Block::Stone,
            4 => Block::Water,
            _ => Block::Air,
        })
    }

    pub fn surface_height(&self, x: usize, z: usize) -> Option<u8> {
        if x >= CHUNK_SIZE || z >= CHUNK_SIZE {
            return None;
        }
        Some(self.heights[z * CHUNK_SIZE + x])
    }

    pub fn block_count(&self) -> usize {
        self.blocks.len()
    }
}

fn index(x: usize, y: usize, z: usize) -> usize {
    (y * CHUNK_SIZE + z) * CHUNK_SIZE + x
}

// Integer-only value noise: deterministic across platforms and builds.
pub fn terrain_height(seed: u64, x: i32, z: i32) -> usize {
    let mut value = seed
        ^ (x as i64 as u64).wrapping_mul(0x9E37_79B9_7F4A_7C15)
        ^ (z as i64 as u64).wrapping_mul(0xBF58_476D_1CE4_E5B9);
    value ^= value >> 30;
    value = value.wrapping_mul(0xBF58_476D_1CE4_E5B9);
    value ^= value >> 27;
    value = value.wrapping_mul(0x94D0_49BB_1331_11EB);
    value ^= value >> 31;
    18 + (value % 17) as usize
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn chunk_has_expected_dimensions() {
        let chunk = Chunk::generate(42, 0, 0);
        assert_eq!(chunk.block_count(), 16 * 64 * 16);
    }

    #[test]
    fn generation_is_deterministic() {
        let a = Chunk::generate(1234, -2, 7);
        let b = Chunk::generate(1234, -2, 7);
        for z in 0..CHUNK_SIZE {
            for x in 0..CHUNK_SIZE {
                assert_eq!(a.surface_height(x, z), b.surface_height(x, z));
            }
        }
    }

    #[test]
    fn surface_is_grass_and_outside_is_none() {
        let chunk = Chunk::generate(9, 0, 0);
        let y = chunk.surface_height(3, 5).unwrap() as usize;
        assert_eq!(chunk.block_at(3, y, 5), Some(Block::Grass));
        assert_eq!(chunk.block_at(16, 0, 0), None);
        assert_eq!(chunk.block_at(0, 64, 0), None);
    }
}
