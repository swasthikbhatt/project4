<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Student Profile</title>
    <style>
        * { box-sizing: border-box; }
        body { font-family: "Segoe UI", Arial, sans-serif; margin: 0; padding: 28px; background: #eef1f6; color: #1d2433; }
        .layout { max-width: 1100px; margin: 0 auto; display: grid; grid-template-columns: 290px 1fr; gap: 22px; }

        /* Left profile panel */
        .profile { background: linear-gradient(160deg, #5b3df5, #1fb6a6); color: #fff; border-radius: 16px; padding: 30px 22px; text-align: center; align-self: start; }
        .avatar { width: 96px; height: 96px; margin: 0 auto 14px; border-radius: 50%; background: rgba(255,255,255,.22); border: 3px solid rgba(255,255,255,.7); display: flex; align-items: center; justify-content: center; font-size: 40px; font-weight: 700; }
        .profile h1 { margin: 0 0 6px; font-size: 22px; }
        .profile .sub { font-size: 13px; opacity: .9; margin: 3px 0; word-break: break-all; }
        .pill { display: inline-block; margin-top: 12px; padding: 4px 14px; border-radius: 20px; background: rgba(255,255,255,.25); font-size: 12px; font-weight: 700; letter-spacing: .5px; }
        .stats { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-top: 22px; }
        .stat { background: rgba(255,255,255,.16); border-radius: 12px; padding: 10px 6px; }
        .stat b { display: block; font-size: 20px; }
        .stat span { font-size: 11px; opacity: .9; }
        .print-btn { margin-top: 22px; width: 100%; padding: 10px; border: 0; border-radius: 10px; background: #fff; color: #5b3df5; font-weight: 700; cursor: pointer; }

        /* Right cards */
        .cards { display: grid; grid-template-columns: 1fr 1fr; gap: 18px; }
        .card { background: #fff; border-radius: 14px; padding: 20px 22px; box-shadow: 0 2px 8px rgba(20,30,60,.07); border-top: 4px solid #5b3df5; }
        .card.wide { grid-column: 1 / -1; }
        .card.teal { border-top-color: #1fb6a6; }
        .card.orange { border-top-color: #f59e0b; }
        .card.danger { border-top-color: #e5484d; background: #fff6f6; }
        .card h2 { margin: 0 0 14px; font-size: 15px; color: #3b3f5c; }
        dl { margin: 0; }
        .row { display: flex; justify-content: space-between; gap: 14px; padding: 8px 0; border-bottom: 1px dashed #e3e6ee; font-size: 14px; }
        .row:last-child { border-bottom: 0; }
        dt { color: #7a8094; }
        dd { margin: 0; font-weight: 600; text-align: right; word-break: break-word; }
        .tag { display: inline-block; padding: 2px 10px; border-radius: 8px; font-size: 12px; font-weight: 700; background: #ece8ff; color: #4a2fd8; }
        .tag.ok { background: #dcf5ee; color: #0b7a66; }
        .tag.bad { background: #ffe1e1; color: #c0292e; }
        .stars { color: #f5a623; letter-spacing: 2px; }
        .stars .off { color: #d7dbe6; }
        .note { font-size: 12px; color: #c0292e; margin: 0 0 10px; }
        a { color: #4a2fd8; }

        @media (max-width: 860px) { .layout { grid-template-columns: 1fr; } .cards { grid-template-columns: 1fr; } }
        @media print { body { background: #fff; padding: 0; } .print-btn { display: none; } }
    </style>
</head>
<body>

<%-- "wisconsinStudent" must match model.addAttribute("wisconsinStudent", ...) in the controller --%>
<c:set var="s" value="${wisconsinStudent}" />

<div class="layout">

    <!-- LEFT: profile panel -->
    <aside class="profile">
        <div class="avatar"><c:out value="${fn:toUpperCase(fn:substring(s.firstName, 0, 1))}" /></div>
        <h1><c:out value="${s.firstName}" /> <c:out value="${s.lastName}" /></h1>
        <div class="sub"><c:out value="${s.email}" default="-" /></div>
        <div class="sub">Student ID: <c:out value="${s.id}" /></div>
        <span class="pill"><c:out value="${s.status}" /></span>

        <div class="stats">
            <div class="stat"><b><c:out value="${s.rollNumber}" /></b><span>Roll No</span></div>
            <div class="stat"><b><c:out value="${s.age}" /></b><span>Age</span></div>
            <div class="stat"><b><c:out value="${s.totalMarksInAllSubjects}" /></b><span>Total Marks</span></div>
            <div class="stat">
                <b><c:choose>
                    <c:when test="${not empty s.ratingFromTeachers}"><c:out value="${s.ratingFromTeachers}" />/5</c:when>
                    <c:otherwise>-</c:otherwise>
                </c:choose></b>
                <span>Rating</span>
            </div>
        </div>

        <button type="button" class="print-btn" onclick="window.print()">Print / Save as PDF</button>
    </aside>

    <!-- RIGHT: cards -->
    <main class="cards">

        <section class="card wide">
            <h2>About</h2>
            <p style="margin:0;font-size:14px;line-height:1.6;"><c:out value="${s.studentBio}" default="No bio available." /></p>
        </section>

        <section class="card">
            <h2>Personal Details</h2>
            <dl>
                <div class="row"><dt>First name</dt><dd><c:out value="${s.firstName}" default="-" /></dd></div>
                <div class="row"><dt>Last name</dt><dd><c:out value="${s.lastName}" default="-" /></dd></div>
                <div class="row"><dt>Date of birth</dt><dd><c:out value="${s.student_date_of_birth}" default="-" /></dd></div>
                <div class="row"><dt>Gender</dt><dd><c:out value="${s.gender}" default="-" /></dd></div>
                <div class="row"><dt>Email</dt><dd><c:out value="${s.email}" default="-" /></dd></div>
            </dl>
        </section>

        <section class="card teal">
            <h2>Academic Details</h2>
            <dl>
                <div class="row"><dt>Status</dt><dd><span class="tag"><c:out value="${s.status}" /></span></dd></div>
                <div class="row"><dt>Status (ordinal)</dt><dd><span class="tag"><c:out value="${s.statusOrdinal}" /></span></dd></div>
                <div class="row"><dt>Admission date</dt><dd><c:out value="${s.admissionDate}" default="-" /></dd></div>
                <div class="row"><dt>Expected graduation</dt><dd><c:out value="${s.expectedGraduationDate}" default="-" /></dd></div>
                <div class="row"><dt>Major project</dt><dd><c:out value="${s.majorProjectTitle}" default="-" /></dd></div>
                <div class="row"><dt>Cultural activities</dt><dd><c:out value="${s.culturalActivitiesStatus}" default="-" /></dd></div>
                <div class="row">
                    <dt>Teacher rating</dt>
                    <dd class="stars">
                        <c:choose>
                            <c:when test="${not empty s.ratingFromTeachers}">
                                <c:forEach begin="1" end="5" var="i">
                                    <c:choose>
                                        <c:when test="${i <= s.ratingFromTeachers}">&#9733;</c:when>
                                        <c:otherwise><span class="off">&#9733;</span></c:otherwise>
                                    </c:choose>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>-</c:otherwise>
                        </c:choose>
                    </dd>
                </div>
            </dl>
        </section>

        <section class="card orange">
            <h2>Fees</h2>
            <dl>
                <div class="row">
                    <dt>School fees</dt>
                    <dd>
                        <c:choose>
                            <c:when test="${not empty s.schoolFees}">
                                <fmt:formatNumber value="${s.schoolFees}" type="number" minFractionDigits="2" maxFractionDigits="2" />
                            </c:when>
                            <c:otherwise>-</c:otherwise>
                        </c:choose>
                    </dd>
                </div>
                <div class="row"><dt>Fee due date</dt><dd><c:out value="${s.feeDueDate}" default="-" /></dd></div>
            </dl>
        </section>

        <section class="card">
            <h2>Links &amp; Consent</h2>
            <dl>
                <div class="row">
                    <dt>Portfolio</dt>
                    <dd>
                        <c:choose>
                            <c:when test="${not empty s.portfolioLink}">
                                <a href="<c:out value='${s.portfolioLink}' />" target="_blank" rel="noopener">Open</a>
                            </c:when>
                            <c:otherwise>-</c:otherwise>
                        </c:choose>
                    </dd>
                </div>
                <div class="row">
                    <dt>Resume</dt>
                    <dd>
                        <c:choose>
                            <c:when test="${not empty s.resumeLink}">
                                <a href="<c:out value='${s.resumeLink}' />" target="_blank" rel="noopener">Open</a>
                            </c:when>
                            <c:otherwise>-</c:otherwise>
                        </c:choose>
                    </dd>
                </div>
                <div class="row">
                    <dt>Blood donation consent</dt>
                    <dd>
                        <c:choose>
                            <c:when test="${s.consentForBloodDonation}"><span class="tag ok">Yes</span></c:when>
                            <c:otherwise><span class="tag bad">No</span></c:otherwise>
                        </c:choose>
                    </dd>
                </div>
            </dl>
        </section>

        <section class="card danger">
            <h2>Sensitive Details</h2>
            <p class="note">Confidential. Do not share this page.</p>
            <dl>
                <div class="row"><dt>SSN number</dt><dd><c:out value="${s.ssnNumber}" default="-" /></dd></div>
                <div class="row"><dt>Portal password</dt><dd><c:out value="${s.collegePortalPassword}" default="-" /></dd></div>
            </dl>
        </section>

        <section class="card wide teal">
            <h2>Record Info</h2>
            <dl>
                <div class="row">
                    <dt>Record status</dt>
                    <dd>
                        <c:choose>
                            <c:when test="${s.isDeleted}"><span class="tag bad">Deleted</span></c:when>
                            <c:otherwise><span class="tag ok">Active</span></c:otherwise>
                        </c:choose>
                    </dd>
                </div>
                <div class="row"><dt>Deleted at</dt><dd><c:out value="${s.deletedAt}" default="-" /></dd></div>
                <div class="row"><dt>Created by</dt><dd><c:out value="${s.createdBy}" default="-" /></dd></div>
                <div class="row"><dt>Created at</dt><dd><c:out value="${s.createdAt}" default="-" /></dd></div>
                <div class="row"><dt>Updated by</dt><dd><c:out value="${s.updatedBy}" default="-" /></dd></div>
                <div class="row"><dt>Updated at</dt><dd><c:out value="${s.updatedAt}" default="-" /></dd></div>
            </dl>
        </section>

    </main>
</div>

</body>
</html>