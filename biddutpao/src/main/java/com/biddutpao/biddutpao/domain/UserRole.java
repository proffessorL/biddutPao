package com.biddutpao.biddutpao.domain;

/**
 * The three account types supported by Biddut Pao.
 *
 * <ul>
 *   <li>{@code PROSUMER} — owns generation/storage, can sell and buy energy.</li>
 *   <li>{@code CONSUMER} — buys energy only, cannot publish listings.</li>
 *   <li>{@code ADMIN} — grid operator, full access including diagnostics and H2 console.</li>
 * </ul>
 */
public enum UserRole {
    PROSUMER,
    CONSUMER,
    ADMIN
}
