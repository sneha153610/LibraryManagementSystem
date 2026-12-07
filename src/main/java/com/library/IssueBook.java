
package com.library;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "issued_books")
public class IssueBook {

    @Id
    private String issueId;

    private String bookId;
    private String studentId;
    private String issueDate;
    private String dueDate;
    private String returnDate;
    private Integer penalty = 0;
    private String status;

    public IssueBook() {
    }

    public String getIssueId() {
        return issueId;
    }

    public void setIssueId(String issueId) {
        this.issueId = issueId;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(String issueDate) {
        this.issueDate = issueDate;
    }

    public String getDueDate() {
    return dueDate;
}

public void setDueDate(String dueDate) {
    this.dueDate = dueDate;
}

public Integer getPenalty() {
    return penalty;
}

public void setPenalty(Integer penalty) {
    this.penalty = penalty;
}

 public String getReturnDate() {
        return returnDate;
}

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
