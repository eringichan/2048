package com.example.demo.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface HighTileMapper {
	void insert(@Param("tile") int tile);
	Integer selectMaxTile();

}
