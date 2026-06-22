package com.flashlearn.repository;

import com.flashlearn.entity.Category;
import com.flashlearn.entity.Word;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WordRepository extends JpaRepository<Word, Long> {

    List<Word> findByCategory(Category category);
}
