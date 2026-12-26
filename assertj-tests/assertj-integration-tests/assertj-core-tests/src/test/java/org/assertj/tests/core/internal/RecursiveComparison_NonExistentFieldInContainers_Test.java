/*
 * Copyright 2012-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.assertj.tests.core.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.BDDAssertions.then;
import static org.assertj.core.api.BDDAssertions.thenIllegalArgumentException;
import static org.assertj.tests.core.util.AssertionsUtil.expectAssertionError;
import static org.junit.jupiter.api.Timeout.ThreadMode.SEPARATE_THREAD;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicReferenceArray;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests for AssertJ issue #3354.
 * <p>
 * Verifies that comparing a non-existent field within a container (Iterable, Array, Optional, AtomicReference, AtomicReferenceArray)
 * correctly throws an {@link IllegalArgumentException}.
 *
 * @author Dongmin Cha
 */
@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
class RecursiveComparison_NonExistentFieldInContainers_Test {

  static class Player {
    String name;

    Player(String name) {
      this.name = name;
    }
  }

  static class TeamWithList {
    List<Player> players;

    TeamWithList(List<Player> players) {
      this.players = players;
    }
  }

  static class TeamWithSet {
    Set<Player> players;

    TeamWithSet(Set<Player> players) {
      this.players = players;
    }
  }

  static class TeamWithArray {
    Player[] players;

    TeamWithArray(Player[] players) {
      this.players = players;
    }
  }

  static class TeamWithOptionalPlayer {
    Optional<Player> player;

    TeamWithOptionalPlayer(Optional<Player> player) {
      this.player = player;
    }
  }

  static class TeamWithAtomicReferencePlayer {
    AtomicReference<Player> player;

    TeamWithAtomicReferencePlayer(AtomicReference<Player> player) {
      this.player = player;
    }
  }

  static class TeamWithAtomicReferenceArray {
    AtomicReferenceArray<Player> players;

    TeamWithAtomicReferenceArray(Player... players) {
      this.players = new AtomicReferenceArray<>(players);
    }
  }

  static class Document {
    Path path;

    Document(Path path) {
      this.path = path;
    }
  }

  @Nested
  @DisplayName("for Iterable containers (List/Set)")
  class ForIterable {

    @Test
    void should_throw_exception_when_comparing_non_existent_field_in_list() {
      // GIVEN
      var actual = new TeamWithList(List.of(new Player("Son")));
      var expected = new TeamWithList(List.of(new Player("Maddison")));
      // WHEN & THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("players.salary")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("players.salary");
    }

    @Test
    void should_throw_exception_when_comparing_non_existent_field_in_set() {
      // GIVEN
      var actual = new TeamWithSet(Set.of(new Player("Son")));
      var expected = new TeamWithSet(Set.of(new Player("Maddison")));
      // WHEN & THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("players.salary")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("players.salary");
    }
  }

  @Nested
  @DisplayName("for Array containers")
  class ForArray {

    @Test
    void should_throw_exception_when_comparing_non_existent_field_in_array() {
      // GIVEN
      var actual = new TeamWithArray(new Player[] { new Player("Son") });
      var expected = new TeamWithArray(new Player[] { new Player("Maddison") });
      // WHEN & THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("players.salary")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("players.salary");
    }
  }

  @Nested
  @DisplayName("for Optional wrappers")
  class ForOptional {

    @Test
    void should_throw_exception_when_comparing_non_existent_field_in_optional() {
      // GIVEN
      var actual = new TeamWithOptionalPlayer(Optional.of(new Player("Son")));
      var expected = new TeamWithOptionalPlayer(Optional.of(new Player("Kane")));
      // WHEN & THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("player.salary")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("player.salary");
    }
  }

  @Nested
  @DisplayName("for AtomicReference wrappers")
  class ForAtomicReference {

    @Test
    void should_throw_exception_when_comparing_non_existent_field_in_atomic_reference() {
      // GIVEN
      var actual = new TeamWithAtomicReferencePlayer(new AtomicReference<>(new Player("Son")));
      var expected = new TeamWithAtomicReferencePlayer(new AtomicReference<>(new Player("Kane")));
      // WHEN & THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("player.salary")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("player.salary");
    }
  }

  @Nested
  @DisplayName("for AtomicReferenceArray containers")
  class ForAtomicReferenceArray {

    @ParameterizedTest
    @ValueSource(strings = { "players.name", "players.salary", "players.array.name", "players.array[00].name",
        "players.array[0].salary" })
    void should_throw_exception_when_comparing_non_existent_field_in_atomic_reference_array(String field) {
      // GIVEN
      var actual = new TeamWithAtomicReferenceArray(new Player("Son"));
      var expected = new TeamWithAtomicReferenceArray(new Player("Kane"));
      // WHEN/THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields(field)
                                                                        .isEqualTo(expected))
                                    .withMessageContaining(field);
    }

    @Test
    void should_only_compare_given_field_of_atomic_reference_array_element() {
      // GIVEN
      var actual = new TeamWithAtomicReferenceArray(new Player("Son"), new Player("Kane"));
      var expected = new TeamWithAtomicReferenceArray(new Player("Son"), new Player("Maddison"));
      // WHEN/THEN
      then(actual).usingRecursiveComparison()
                  .comparingOnlyFields("players.array[0].name")
                  .isEqualTo(expected);
    }

    @Test
    void should_fail_when_compared_field_of_atomic_reference_array_element_differs() {
      // GIVEN
      var actual = new TeamWithAtomicReferenceArray(new Player("Son"), new Player("Kane"));
      var expected = new TeamWithAtomicReferenceArray(new Player("Son"), new Player("Maddison"));
      // WHEN
      var assertionError = expectAssertionError(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("players.array[1].name")
                                                                        .isEqualTo(expected));
      // THEN
      then(assertionError).hasMessageContaining("field/property 'players.array[1].name' differ");
    }
  }

  @Nested
  @DisplayName("for Path, an Iterable containing itself")
  class ForPath {

    @ParameterizedTest
    @ValueSource(strings = { "report.txt", "docs/report.txt", "/" })
    // a regression would loop forever, fail instead of hanging the build
    // a separate thread is needed as the loop does not react to the interruption used by the default thread mode
    @Timeout(value = 10, threadMode = SEPARATE_THREAD)
    void should_throw_exception_when_comparing_non_existent_field_in_path(String path) {
      // GIVEN
      var actual = new Document(Path.of(path));
      var expected = new Document(Path.of("other.txt"));
      // WHEN/THEN
      thenIllegalArgumentException().isThrownBy(() -> assertThat(actual).usingRecursiveComparison()
                                                                        .comparingOnlyFields("path.size")
                                                                        .isEqualTo(expected))
                                    .withMessageContaining("path.size");
    }
  }
}
