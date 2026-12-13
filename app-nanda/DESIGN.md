---
version: alpha
name: Buddy Daily
description: Dark Material 3 design for the Buddy Daily Android wellness app.
colors:
  primary: "#60E0DF"
  on-primary: "#002E33"
  primary-container: "#123F49"
  on-primary-container: "#C2F7F5"
  secondary: "#FFCE79"
  on-secondary: "#392500"
  secondary-container: "#18414E"
  on-secondary-container: "#B7F6F4"
  tertiary: "#BBB4FF"
  on-tertiary: "#241F4A"
  background: "#071625"
  on-background: "#F3F8FD"
  surface: "#102437"
  on-surface: "#F3F8FD"
  surface-variant: "#1B3549"
  on-surface-variant: "#AFC4D5"
  surface-container-lowest: "#071625"
  surface-container-low: "#0C1E30"
  surface-container: "#102437"
  surface-container-high: "#152D41"
  surface-container-highest: "#1B3549"
  outline: "#68879C"
  outline-variant: "#284155"
  error: "#FFA49A"
  on-error: "#3B0805"
typography:
  headline-medium: { fontFamily: 'Roboto, sans-serif', fontSize: 28px, lineHeight: 36px, fontWeight: 400 }
  headline-small: { fontFamily: 'Roboto, sans-serif', fontSize: 24px, lineHeight: 32px, fontWeight: 700 }
  title-large: { fontFamily: 'Roboto, sans-serif', fontSize: 20px, lineHeight: 28px, fontWeight: 700 }
  title-medium: { fontFamily: 'Roboto, sans-serif', fontSize: 16px, lineHeight: 24px, fontWeight: 600 }
  body-large: { fontFamily: 'Roboto, sans-serif', fontSize: 16px, lineHeight: 24px, fontWeight: 400 }
  body-medium: { fontFamily: 'Roboto, sans-serif', fontSize: 14px, lineHeight: 20px, fontWeight: 400 }
  body-small: { fontFamily: 'Roboto, sans-serif', fontSize: 12px, lineHeight: 16px, fontWeight: 400 }
  label-large: { fontFamily: 'Roboto, sans-serif', fontSize: 14px, lineHeight: 20px, fontWeight: 600 }
  label-medium: { fontFamily: 'Roboto, sans-serif', fontSize: 12px, lineHeight: 16px, fontWeight: 500 }
rounded:
  card: 20px
  check-in-card: 24px
  care-choice: 18px
spacing:
  screen-inset: 20px
  today-section-gap: 12px
  care-section-gap: 12px
  check-in-content-gap: 14px
  choice-gap: 8px
components:
  app-bar:
    backgroundColor: "{colors.background}"
    textColor: "{colors.on-surface}"
    typography: "{typography.title-large}"
  today-heading:
    backgroundColor: "{colors.background}"
    textColor: "{colors.on-background}"
    typography: "{typography.title-large}"
  navigation-item:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface-variant}"
    typography: "{typography.label-medium}"
  navigation-item-selected:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.primary}"
    typography: "{typography.label-medium}"
  content-card:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    rounded: "{rounded.card}"
  check-in-card:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.on-surface}"
    typography: "{typography.title-large}"
    rounded: "{rounded.check-in-card}"
    padding: "{spacing.screen-inset}"
  check-in-button:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    typography: "{typography.title-medium}"
    height: 54px
  care-choice:
    backgroundColor: "{colors.surface}"
    rounded: "{rounded.care-choice}"
  care-choice-selected:
    backgroundColor: "{colors.primary-container}"
    rounded: "{rounded.care-choice}"
  progress-track:
    backgroundColor: "{colors.surface-variant}"
  validation-message:
    backgroundColor: "{colors.background}"
    textColor: "{colors.error}"
    typography: "{typography.body-medium}"
---

# Buddy Daily

## Overview

Buddy Daily is a private Android wellness journal for daily check-ins, weekly routines, trends, and personal tools. Use calm, direct guidance and a dark Material 3 canvas. The Android Compose implementation defines the behavior. The Stitch screens use synthetic data to illustrate the layout.

## Colors

Use deep navy for the page, lighter navy for cards and navigation, and an aqua accent for actions and progress. Summary cards blend from surface to primary container. Amber, aqua, and lavender distinguish the sun, partly cloudy sky, and rain. Keep error messages salmon. Pair fills with the corresponding Material text colors.

## Typography

Use the existing Material 3 headline, title, body, and label roles. The type scale uses Roboto for mockups and a system sans-serif fallback for Korean. Pixel values describe the reference mockup at 1×. Compose uses `sp` for text and `dp` for geometry.

## Layout

Use a scrollable single-column mobile layout with a top app bar and four bottom tabs in this order. Today, Plan, Insights, Tools (`오늘`, `플랜`, `인사이트`, `더보기`).

- **Today** places the date, illustration, and start or edit action together. The orb measures 92 dp before check-in and 62 dp after, with a 56 dp fallback when width is constrained. Omit it when width or font scale leaves too little room for the title. The three equal-width weather choices follow, with an 8 dp gap, optional tags and up to three quick actions. The seven-day summary counts eligible days since each routine was created.
- **Plan** shows the Monday–Sunday date range and a progress ring for the weekly target. Each routine has three segments and a separate toggle for today. Keep the actual count visible above the target. Confirm deletion before removing a routine and its history.
- **Insights** places last week’s review above a rolling seven-day history. Filled dots indicate a check-in or care record, hollow dots indicate an empty date. Dates with records open their details when privacy mode is off. The 7- and 28-day charts use a 1–5 scale and break the line at missing dates.
- **Tools** groups measurements, the routine plan, check-in, recent records, and the morning reminder. Explain the effect of privacy mode on recent apps and screenshots. Device authentication has a separate switch.

## Shapes

Keep 20 dp horizontal insets. Round summary cards to 24 dp, content cards to 20 dp and weather tiles to 18 dp. Each weather tile has a 30 dp icon and a 1 dp outline. Selection adds a checkmark and increases the outline to 2 dp.

## Motion & Micro-interaction

Animate the condition selection's colors over 220 ms. Fade in updated check-in content over 220 ms while the previous content fades out over 120 ms. Preserve the thicker selected border and radio selection semantics.

## Voice & Content Strategy

Use short, supportive, localized language. The Korean care-weather choices are `편안해요`, `조금 신경 쓰여요`, and `확인이 필요해요`. Keep saved, empty, and hidden states visually distinct. Use `숨김` when a recorded check-in value is masked.

## Components

- **Top app bar** displays the app name and a lock toggle with the current privacy state. On compact screens the state remains available to screen readers.
- **Daily check-in card** shows a start button when empty and an edit button when saved. The saved card keeps its sleep, stress, and energy labels visible while privacy mode masks their values.
- **Care weather** uses three labeled weather icons for single selection. Selecting a condition saves it. The optional sweat, friction, and dryness chips become available after a condition is selected.
- **Bottom navigation** uses an icon and a text label for each tab via `NavigationSuiteScaffold` (bottom bar on compact, rail on medium, drawer on expanded) paired with a collapsible `TopAppBar`. The active icon and label use primary aqua. Reserve space for the adaptive banner only when ads can load.

## Design references

- Show privacy mode enabled in the baseline mockup. Use synthetic values for all screen references, including screenshots provided to Stitch.
- Preserve the existing hierarchy and localized labels when exploring visual changes. Recheck the fit with Korean labels and Android font scaling.
- Update this file alongside accepted changes to the Compose theme or component rules. Source references are [NandaTheme.kt](src/main/java/com/keelim/nandadiagnosis/ui/theme/NandaTheme.kt), [WellnessScreen.kt](src/main/java/com/keelim/nandadiagnosis/wellness/ui/WellnessScreen.kt), and [BuddyScreen.kt](src/main/java/com/keelim/nandadiagnosis/wellness/ui/BuddyScreen.kt).
