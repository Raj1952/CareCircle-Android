# CareCircle

**Quiet peace of mind for aging parents and the families who love them.**

CareCircle is a private, family-only well-being companion designed around one simple promise: parents stay independent and reassured with a single morning tap, while adult children stay informed without turning love into constant phone tag.

This showcase covers the **native Android** companion experience to CareCircle for iOS, connected to a private, family-isolated backend (underlying architecture and coordination engine maintained privately).

### Why Families Choose CareCircle

- **One-Tap Mornings** — Aging parents never have to navigate menus, feeds, or settings; one unmistakable button confirms they are okay each day.
- **Calm Grace Window** — A gentle 90-minute buffer prevents false panic on slow mornings before notifying the rest of the family.
- **Shared Care Without Chaos** — Siblings share weekly visits, medication visibility, doctor records, and alert follow-ups in one calm place instead of scattered group chats.
- **Private Family Circle** — Strictly invite-only households with no ads, no social feeds, no public profiles, and no third-party noise.

---

## How It Works

Every morning follows a quiet, predictable rhythm — silent when everything is well, clear and coordinated when someone needs a check-in.

```mermaid
flowchart TD
    Join["Join or Create a Private Family Circle"] --> Morning["Parent's Morning Check-In\n(One calm tap: 'I'm okay today.')"]
    Morning --> Table["Family's Glanceable Table\n(Instant status at a glance)"]
    Morning -.->|"Not yet checked in"| Grace["Gentle Grace Window\n(90 minutes to catch up calmly)"]
    Grace -.->|"Parent taps in time"| Table
    Grace -.->|"Window elapses"| Alert["Coordinated Family Alert\n(Everyone sees who needs a call)"]
    Alert --> Resolve["Resolved Together\n(One family member marks it handled)"]
    Resolve --> History["Shared Peace-of-Mind History\n(Logged quietly for the whole circle)"]
```

---

## Visual Design Philosophy

Most care apps feel like hospital charts or noisy alarm panels. CareCircle is intentionally designed to feel like a quiet note on the kitchen table instead.

Every surface rests on **warm paper tones** and soft woven neutrals rather than harsh stark whites or cold grays. **High-contrast typography** makes names, times, and instructions effortless to read across generations, while **generous tap targets** and subtle touch feedback ensure parents never struggle with tiny buttons or accidental presses. Status colors are used with restraint — warm clay when someone is safely checked in, muted gold during the quiet grace window, and brick red only when a real follow-up is needed — with **zero distracting clutter, flashing badges, or anxious pop-ups**.

---

## Screen-by-Screen Product Walkthrough

### Chapter 1: Getting Started (Onboarding)

A calm, passwordless welcome that pairs each person with the right experience — whether they are checking in each morning or coordinating care for a parent.

<table>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/01-welcome.png" width="240" alt="CareCircle welcome screen introducing one-tap check-ins, quiet grace periods, and private family circles" />
    </td>
    <td valign="top">
      <h3>1. Welcome</h3>
      <p><strong>What it does:</strong> Introduces CareCircle's concentric emblem, mission, and three core promises — one-tap daily check-ins, a quiet grace period, and a strictly private family circle — with clear options to start fresh or enter an invite code.</p>
      <p><strong>How it connects:</strong> The very first screen new members see. Tapping <em>Get Started</em> or <em>I have an invite code</em> flows directly into phone sign-in (with invite-code holders pre-selected to join an existing household later).</p>
      <p><strong>Why it helps:</strong> Sets calm, trustworthy expectations before asking for any personal details, reassuring skeptical parents and overwhelmed families alike.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/02-phone-login.png" width="240" alt="Passwordless phone number sign-in screen with country selector" />
    </td>
    <td valign="top">
      <h3>2. Phone Sign-In</h3>
      <p><strong>What it does:</strong> Provides passwordless sign-in using a mobile number and country code selector, enabling <em>Continue with SMS</em> only once a complete phone number is entered.</p>
      <p><strong>How it connects:</strong> Follows the Welcome screen (or returns to it via <em>Back</em>). Submitting a valid number sends a one-time code and advances to verification.</p>
      <p><strong>Why it helps:</strong> Removes forgotten passwords and complex reset flows — the number a parent already knows is all they ever need.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/03-otp-verification.png" width="240" alt="Six-digit SMS verification code entry screen with resend timer" />
    </td>
    <td valign="top">
      <h3>3. Verification Code</h3>
      <p><strong>What it does:</strong> Displays six spacious digit boxes with clear active-cell highlighting and a gentle resend countdown so anyone can enter their SMS code comfortably.</p>
      <p><strong>How it connects:</strong> Reached right after Phone Sign-In (with <em>Back</em> to edit the number). Entering the sixth digit automatically verifies and moves on to profile setup.</p>
      <p><strong>Why it helps:</strong> Fewer taps and forgiving, oversized boxes prevent mistypes while keeping access secure for the family.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/04-profile-setup.png" width="240" alt="Role selection screen choosing between Parent Mode and Family Caregiver with display name entry" />
    </td>
    <td valign="top">
      <h3>4. Profile &amp; Role Setup</h3>
      <p><strong>What it does:</strong> Asks how the member will use CareCircle — <em>Parent Mode</em> or <em>Family Caregiver</em> — and captures a familiar display name such as "Mom", "Dad", or "Alice".</p>
      <p><strong>How it connects:</strong> Follows SMS verification and carries the chosen role and name forward into family circle setup.</p>
      <p><strong>Why it helps:</strong> Ensures every person immediately receives an interface, wording, and notification style tailored to their real role in the family.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/05-family-setup.png" width="240" alt="Family circle setup screen toggling between Create Circle and Join Circle" />
    </td>
    <td valign="top">
      <h3>5. Family Circle Setup</h3>
      <p><strong>What it does:</strong> Lets families switch cleanly between creating a brand-new household circle by name (for example, "The Johnsons") or joining an existing one with a six-character invite code.</p>
      <p><strong>How it connects:</strong> Follows Profile &amp; Role Setup and connects the member to their private household before continuing to notification setup.</p>
      <p><strong>Why it helps:</strong> Keeps every family completely separate and makes bringing siblings or a second parent on board effortless.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/06-notification-permission.png" width="240" alt="Calm pre-permission screen previewing a sample CareCircle notification" />
    </td>
    <td valign="top">
      <h3>6. Notification Permission</h3>
      <p><strong>What it does:</strong> Explains in plain language what alerts CareCircle will send — complete with a realistic preview card — tailored to whether the person is a parent or a family caregiver.</p>
      <p><strong>How it connects:</strong> The final onboarding step. Choosing <em>Turn on Notifications</em> (or <em>Maybe later</em>) opens the member's dedicated home screen: Parent Mode or the Family Dashboard.</p>
      <p><strong>Why it helps:</strong> Builds trust before asking for permission, so important morning reminders and missed check-in alerts actually reach the people who need them.</p>
    </td>
  </tr>
</table>

---

### Chapter 2: Parent Mode

Crafted for aging parents who want dignity, simplicity, and independence — one serene screen with nothing confusing to tap by mistake.

<table>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/07-parent-home-unchecked.png" width="240" alt="Parent Mode home screen with a large circular button reading I'm okay today and daily medications below" />
    </td>
    <td valign="top">
      <h3>7. Parent Home — Morning Check-In</h3>
      <p><strong>What it does:</strong> Centers the entire screen on one large, unmistakable circular button reading <em>"I'm okay today."</em>, paired with a straightforward <em>Today's Medications</em> checklist below and a quiet <em>Help</em> button in the top corner.</p>
      <p><strong>How it connects:</strong> Opens automatically for parents every time they launch CareCircle. Tapping the main circle records today's check-in; tapping any medication checks it off; tapping <em>Help</em> opens the calm emergency sheet.</p>
      <p><strong>Why it helps:</strong> Eliminates menu anxiety and screen clutter — even on a sleepy morning or with tired eyes, reassuring the entire family takes a single tap.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/08-parent-home-checked-in.png" width="240" alt="Parent Mode home screen after checking in, showing You're checked in with timestamp and a checked medication" />
    </td>
    <td valign="top">
      <h3>8. Parent Home — Checked In</h3>
      <p><strong>What it does:</strong> Smoothly transforms the button into a calm neutral circle with a bold checkmark, <em>"You're checked in"</em>, and the exact time confirmed. Completed medications gently cross themselves out.</p>
      <p><strong>How it connects:</strong> Reflects the same morning screen after tapping the check-in circle. Confirmation updates the family's dashboard table right away so everyone knows all is well.</p>
      <p><strong>Why it helps:</strong> Delivers unmistakable, soothing confirmation ("Did it go through?") without flashy animations or lingering pop-ups — and doubles as a personal reminder of taken medications.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/09-parent-help-modal.png" width="240" alt="Calm Parent Help bottom sheet with Call 911 Emergency and Contact Family buttons" />
    </td>
    <td valign="top">
      <h3>9. Help &amp; Emergency Sheet</h3>
      <p><strong>What it does:</strong> Slides up a calm, high-contrast sheet with two oversized choices: a clear <em>Call 911 (Emergency)</em> button that opens the phone dialer and a gentler <em>Contact Family</em> option, plus <em>Close</em>.</p>
      <p><strong>How it connects:</strong> Opened from the understated <em>Help</em> button in the top-right corner of Parent Home. Closing returns seamlessly to the morning check-in screen.</p>
      <p><strong>Why it helps:</strong> Keeps urgent help reliably one tap away without making everyday mornings feel scary or medicalized.</p>
    </td>
  </tr>
</table>

---

### Chapter 3: Family Mode

A calm coordination workspace for adult children and caregivers, organized around five clear tabs: **Dashboard**, **Circle**, **Schedule**, **Health Log**, and **Alerts**.

<table>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/10-family-dashboard.png" width="240" alt="Family Dashboard showing the family table status circles, medications, and weekly care schedule summary" />
    </td>
    <td valign="top">
      <h3>10. Family Dashboard</h3>
      <p><strong>What it does:</strong> Brings the whole household together in one scrollable view featuring the signature <em>Family Table</em> status circles — showing who has checked in, who is waiting, or who is in their grace window — along with today's medications and a summary of this week's care schedule.</p>
      <p><strong>How it connects:</strong> The default home tab for family caregivers. Reflects live updates from Parent Mode and links seamlessly to the Circle, Schedule, Health Log, and Alerts tabs along the bottom bar.</p>
      <p><strong>Why it helps:</strong> Gives busy adult children a complete peace-of-mind check in under two seconds — no "Are you up yet?" text needed.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/11-family-dashboard-alert.png" width="240" alt="Family Dashboard showing a prominent brick-red Missed Check-In Alert banner and Resolve Alert button" />
    </td>
    <td valign="top">
      <h3>11. Active Missed Check-In Alert</h3>
      <p><strong>What it does:</strong> When a parent's morning check-in passes both the cutoff and the quiet 90-minute grace window, a focused brick-red banner surfaces at the top naming who has not checked in alongside a <em>Resolve Alert</em> button, while their seat on the Family Table shifts to red.</p>
      <p><strong>How it connects:</strong> Appears automatically on the Family Dashboard only when an unresolved alert exists. Tapping <em>Resolve Alert</em> opens the resolution sheet right in place.</p>
      <p><strong>Why it helps:</strong> Stays completely quiet on ordinary days, yet makes genuine exceptions impossible to miss when action matters.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/12-resolve-alert-sheet.png" width="240" alt="Resolve Missed Check-In bottom sheet offering Confirmed OK and False Alarm options" />
    </td>
    <td valign="top">
      <h3>12. Resolve Alert Sheet</h3>
      <p><strong>What it does:</strong> Presents two clear, reassuring choices after calling to check on a parent: <em>Confirmed OK</em> (marking them safe and restoring their checked-in status) or <em>False Alarm</em> (dismissing the alert when they were busy or traveling), plus <em>Cancel</em>.</p>
      <p><strong>How it connects:</strong> Triggered from the active banner on the Family Dashboard. Choosing either option clears the alert for everyone in the circle and saves the outcome to Alerts History.</p>
      <p><strong>Why it helps:</strong> Closes the loop across siblings so two people do not panic or duplicate calls once someone has confirmed Mom or Dad is safe.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/13-family-circle.png" width="240" alt="Family Circle screen listing parents and children with phone numbers and role badges" />
    </td>
    <td valign="top">
      <h3>13. Family Circle</h3>
      <p><strong>What it does:</strong> Displays everyone in the private household with initials avatars, names, phone numbers, and clear <em>Parent</em> or <em>Child</em> role labels, along with an <em>Invite Member by Phone</em> button.</p>
      <p><strong>How it connects:</strong> Lives on the <em>Circle</em> tab. Tapping <em>Invite Member by Phone</em> slides up the invitation sheet to grow the household.</p>
      <p><strong>Why it helps:</strong> Makes it transparent at a glance who can see check-ins and who shares care responsibilities — strictly inside the family.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/14-invite-member-sheet.png" width="240" alt="Invite Member bottom sheet with name, phone number, and Parent or Child role picker" />
    </td>
    <td valign="top">
      <h3>14. Invite Member Sheet</h3>
      <p><strong>What it does:</strong> Provides a focused form to add a loved one by entering their full name, phone number, and selecting whether they are joining as a <em>Parent</em> or <em>Child</em>.</p>
      <p><strong>How it connects:</strong> Opened from the Family Circle tab. Sending the invite adds the member immediately — and adding a parent automatically gives them a seat on the Family Table.</p>
      <p><strong>Why it helps:</strong> Lets one organized family member set up parents and siblings in seconds with no confusing permission trees.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/15-care-schedule.png" width="240" alt="Weekly Care Schedule listing Sunday through Saturday with assigned family members and notes" />
    </td>
    <td valign="top">
      <h3>15. Care Schedule</h3>
      <p><strong>What it does:</strong> Lays out Sunday through Saturday in calm daily cards showing who is visiting, calling, or helping with errands — and clearly marking open days as <em>Unassigned</em> — paired with an <em>Assign Day or Add Note</em> button.</p>
      <p><strong>How it connects:</strong> Lives on the <em>Schedule</em> tab and stays automatically in sync with the weekly summary card on the Family Dashboard. Tapping the action button opens the entry sheet.</p>
      <p><strong>Why it helps:</strong> Replaces buried text threads with a fair, visible weekly plan so caregiving feels shared rather than carried by one sibling alone.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/16-add-schedule-entry-sheet.png" width="240" alt="Add Schedule Entry bottom sheet with day selector, member picker, and notes field" />
    </td>
    <td valign="top">
      <h3>16. Add Schedule Entry Sheet</h3>
      <p><strong>What it does:</strong> Lets any caregiver pick a day of the week, choose who is taking point, and add a short note like "Groceries &amp; lunch" or "Phone call catchup".</p>
      <p><strong>How it connects:</strong> Opened from the Care Schedule tab. Saving updates both the full weekly list and the Family Dashboard overview immediately.</p>
      <p><strong>Why it helps:</strong> Turns quick family favors into clear commitments everyone can count on without extra back-and-forth messages.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/17-health-log.png" width="240" alt="Searchable Health and Prescription Log showing doctor visits, follow-up badges, document preview, and tags" />
    </td>
    <td valign="top">
      <h3>17. Health &amp; Prescription Log</h3>
      <p><strong>What it does:</strong> Organizes doctor visits and prescriptions chronologically with real-time search by doctor name or tag, clear visit dates, optional <em>Follow-up</em> badges, document thumbnails, and readable category tags.</p>
      <p><strong>How it connects:</strong> Lives on the <em>Health Log</em> tab. Tapping <em>Photograph Prescription / Report</em> opens the new record sheet to capture or attach another visit.</p>
      <p><strong>Why it helps:</strong> Ends frantic scrolling through camera rolls during an emergency or specialist appointment — every sibling sees the same up-to-date medical notes.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/18-add-health-record-sheet.png" width="240" alt="Add Health Record bottom sheet with doctor field, date pickers, photo attachment, and custom tags" />
    </td>
    <td valign="top">
      <h3>18. Add Health Record Sheet</h3>
      <p><strong>What it does:</strong> Offers a structured form to log the doctor or clinic name, family member, visit date, optional follow-up date, prescription or report photo, and searchable tags.</p>
      <p><strong>How it connects:</strong> Opened from the Health &amp; Prescription Log tab. Saving places the new record right at the top of the shared timeline for the whole family.</p>
      <p><strong>Why it helps:</strong> Captures essential appointment details while they are still fresh, turning paper prescriptions into organized family memory.</p>
    </td>
  </tr>
  <tr>
    <td width="260" align="center" valign="top">
      <img src="docs/screenshots/19-alerts-history.png" width="240" alt="Alerts and Check-in History screen displaying past incidents with resolution badges, timestamps, and resolver name" />
    </td>
    <td valign="top">
      <h3>19. Alerts History</h3>
      <p><strong>What it does:</strong> Keeps a quiet, chronological log of every missed check-in alert — showing who it concerned, the date, when it triggered, when and by whom it was resolved, and whether it was marked <em>Confirmed OK</em> or <em>False Alarm</em>. On peaceful stretches, it displays a calm empty confirmation.</p>
      <p><strong>How it connects:</strong> Lives on the <em>Alerts</em> tab, automatically recording every incident created and resolved from the Family Dashboard.</p>
      <p><strong>Why it helps:</strong> Gives families transparency and a gentle record over time, making it easy to notice changing routines before they become emergencies.</p>
    </td>
  </tr>
</table>

---

## Dual-Experience Summary

CareCircle respects the reality that aging parents and adult children need completely different tools inside the same family circle.

| Aspect | Parent Experience | Family Experience |
| :--- | :--- | :--- |
| **Goal** | Confirm well-being quickly with dignity and zero stress. | Stay calmly informed and coordinate care together. |
| **Interface Feel** | Single open screen, bold rounded type, oversized targets, warm calm surfaces. | Glanceable table view, refined editorial headings, five focused tabs. |
| **Daily Effort** | One morning tap (plus optional medication checkboxes). | A quick two-second glance when checking in on family. |
| **Safety Net** | Quiet corner <em>Help</em> sheet with direct 911 dialing and family contact. | 90-minute grace window, unmistakable missed alerts, shared resolution, and history. |

---

## Privacy & Trust

CareCircle is built strictly for **private, invite-only family circles**.

- **No ads or data selling** — your family's daily routines and health notes are never monetized.
- **No social feeds or public profiles** — nobody outside your invited household can discover or view your circle.
- **Family-isolated spaces** — every check-in, schedule note, prescription photo, and alert stays inside your own circle.

*Note: CareCircle's underlying architecture, security model, and cloud coordination engine are maintained privately and are not exposed in this showcase.*
