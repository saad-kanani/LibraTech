package com.saad.libratech.repository.csv;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.CSVWriter;
import com.opencsv.ICSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import com.saad.libratech.model.Member;
import com.saad.libratech.repository.MemberRepository;
import com.saad.libratech.util.ValidationUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CsvMemberRepository implements MemberRepository {
    private final Path filePath;
    private static final String[] CSV_HEADER = {
            "id", "fullName", "email",
            "phone", "registrationDate", "active"
    };

    public CsvMemberRepository(String filePath) {
        this.filePath = Path.of(filePath);
    }

    @Override
    public Member save(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null");
        }

        try {
            ensureFileExists();

            List<Member> members = findAll();

            if (members.stream().anyMatch(m -> m.getId().equals(member.getId()))) {
                throw new IllegalArgumentException("Member with the same ID already exists");
            }

            // Check whether the file needs a newline
            if (Files.size(filePath) > 0) {
                String content = Files.readString(filePath, StandardCharsets.UTF_8);

                if (!content.endsWith("\n") && !content.endsWith("\r")) {
                    Files.writeString(
                            filePath,
                            System.lineSeparator(),
                            StandardCharsets.UTF_8,
                            StandardOpenOption.APPEND
                    );
                }
            }

            try (CSVWriter writer = new CSVWriter(
                    Files.newBufferedWriter(filePath, StandardCharsets.UTF_8,
                            StandardOpenOption.CREATE,
                            StandardOpenOption.APPEND),
                    ICSVWriter.DEFAULT_SEPARATOR,
                    ICSVWriter.NO_QUOTE_CHARACTER,
                    ICSVWriter.DEFAULT_ESCAPE_CHARACTER,
                    ICSVWriter.DEFAULT_LINE_END
            )) {

                writer.writeNext(mapMemberToRow(member));
            }

            return member;

        } catch (IOException e) {
            throw new RuntimeException("Error saving book to CSV file", e);
        }
    }

    @Override
    public Optional<Member> findByEmail(String email) {
        if (ValidationUtils.isValidEmail(email)) {
            return Optional.empty();
        }

        return findAll().stream()
                .filter(member -> member.getEmail().equals(email.strip().toLowerCase()))
                .findFirst();
    }

    @Override
    public Optional<Member> findByPhone(String phone) {
        if (ValidationUtils.isValidPhone(phone)) {
            return Optional.empty();
        }

        return findAll().stream()
                .filter(member -> member.getPhone().equals(phone.strip()))
                .findFirst();
    }

    @Override
    public List<Member> findActiveMembers() {
        return findAll().stream()
                .filter(Member::isActive)
                .toList();
    }

    @Override
    public Optional<Member> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }

        return findAll().stream()
                .filter(member -> member.getId().equals(id.strip()))
                .findFirst();
    }

    @Override
    public List<Member> findAll() {
        List<Member> members = new ArrayList<>();

        try (CSVReader reader = new CSVReaderBuilder(Files.newBufferedReader(filePath, StandardCharsets.UTF_8))
                .withSkipLines(1)
                .build()) {
            String[] row;

            while ((row = reader.readNext()) != null) {
                Member member = mapRowToMember(row);
                members.add(member);
            }

        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException("Error reading books CSV file ", e);
        }


        return members;
    }

    @Override
    public boolean update(Member member) {
        List<Member> members = findAll();

        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getId().equals(member.getId())) {
                members.set(i, member);
                modifyCsvFile(members);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean deleteById(String id) {
        List<Member> members = findAll();

        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getId().equals(id)) {
                members.remove(i);
                modifyCsvFile(members);
                return true;
            }
        }

        return false;
    }

    private void modifyCsvFile(List<Member> members) {
        try (CSVWriter writer = new CSVWriter(
                Files.newBufferedWriter(
                        filePath,
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING),
                ICSVWriter.DEFAULT_SEPARATOR,
                ICSVWriter.DEFAULT_QUOTE_CHARACTER,
                ICSVWriter.DEFAULT_ESCAPE_CHARACTER,
                ICSVWriter.DEFAULT_LINE_END)) {

            writer.writeNext(CSV_HEADER, false);

            // Write all books
            members.forEach(book -> writer.writeNext(mapMemberToRow(book), false));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Member mapRowToMember(String[] row) {

        if (row.length != 8) {
            throw new IllegalArgumentException("Invalid member CSV record");
        }

        String id = row[0];
        String fullName = row[1];
        String email = row[2];
        String phone = row[3];


        LocalDate registrationDate = LocalDate.parse(row[4]);

        boolean active = Boolean.parseBoolean(row[5]);

        return new Member(
                id,
                fullName,
                email,
                phone,
                registrationDate,
                active
        );
    }

    private String[] mapMemberToRow(Member member) {
        return new String[]{
                member.getId(),
                member.getFullName(),
                member.getEmail(),
                member.getPhone(),
                String.valueOf(member.getRegistrationDate()),
                String.valueOf(member.isActive()),
        };
    }

    private void ensureFileExists() throws IOException {
        Path parent = filePath.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        if (!Files.exists(filePath) || Files.size(filePath) == 0) {
            try (CSVWriter writer = new CSVWriter(Files.newBufferedWriter(
                    filePath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING))) {
                writer.writeNext(CSV_HEADER);
            }
        }
    }
}
