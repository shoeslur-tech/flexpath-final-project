import React from "react";
import TestRenderer from "react-test-renderer";
import GameCard from "../components/GameCard";

describe("GameCard", () => {
    beforeEach(() => {
        global.sessionStorage = {
            getItem: jest.fn(),
            setItem: jest.fn(),
            removeItem: jest.fn()
        };
    })
    test("owner can manage their game", () => {
        const game = {
            id: 4,
            title: "Skyrim",
            genre: "RPG",
            platform: "PC",
            releaseYear: 2011,
            copiesSold: 65000000,
            username: "user",
            public: false
        };
        sessionStorage.getItem.mockImplementation((key) => {
            if (key === "username") {
                return "user";
            }
            if (key === "roles") {
                return `["USER"]`;
            }
            return null;
        })
        const onEdit = jest.fn();
        const onDelete = jest.fn();
        const renderer = TestRenderer.create(
            <GameCard game={game} onEdit={onEdit} onDelete={onDelete} />
        )
        const buttons = renderer.root.findAllByType("button");
        expect(buttons.length).toBe(2);
        buttons[0].props.onClick();
        buttons[1].props.onClick();
        expect(onEdit).toHaveBeenCalledWith(game);
        expect(onDelete).toHaveBeenCalledWith(game.id);
    })
    test("admin can manage another user's game", () => {
        const game = {
            id: 4,
            title: "Skyrim",
            genre: "RPG",
            platform: "PC",
            releaseYear: 2011,
            copiesSold: 65000000,
            username: "user",
            public: false
        };
        sessionStorage.getItem.mockImplementation((key) => {
            if (key === "username") {
                return "admin";
            }
            if (key === "roles") {
                return `["ADMIN"]`;
            }
            return null;
        })
        const onEdit = jest.fn();
        const onDelete = jest.fn();
        const renderer = TestRenderer.create(
            <GameCard game={game} onEdit={onEdit} onDelete={onDelete} />
        )
        const buttons = renderer.root.findAllByType("button");
        expect(buttons.length).toBe(2);
        buttons[0].props.onClick();
        buttons[1].props.onClick();
        expect(onEdit).toHaveBeenCalledWith(game);
        expect(onDelete).toHaveBeenCalledWith(game.id);
    })
    test("regular user cannot manage another user's game", () => {
        const game = {
            id: 4,
            title: "Skyrim",
            genre: "RPG",
            platform: "PC",
            releaseYear: 2011,
            copiesSold: 65000000,
            username: "user",
            public: true
        };
        sessionStorage.getItem.mockImplementation((key) => {
            if (key === "username") {
                return "otherUser";
            }
            if (key === "roles") {
                return `["USER"]`;
            }
            return null;
        })
        const onEdit = jest.fn();
        const onDelete = jest.fn();
        const renderer = TestRenderer.create(
            <GameCard game={game} onEdit={onEdit} onDelete={onDelete} />
        )
        const buttons = renderer.root.findAllByType("button");
        expect(buttons.length).toBe(0);
    })
})