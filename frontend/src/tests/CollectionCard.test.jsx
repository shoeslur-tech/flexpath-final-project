import React from "react";
import TestRenderer from "react-test-renderer";
import CollectionCard from "../components/CollectionCard";

describe("CollectionCard", () => {
    beforeEach(() => {
        global.sessionStorage = {
            getItem: jest.fn(),
            setItem: jest.fn(),
            removeItem: jest.fn()
        };
        global.fetch = jest.fn();
    })
    test("displays games inside a collection", async () => {
        const collection = {
            id: 1,
            name: "FavoriteRPGs",
            description: "My favorite RPG games",
            username: "user",
            public: true,
            createdAt: "2026-11-28T12:00:00"
        };
        const game = {
            id: 4,
            title: "Skyrim",
            genre: "RPG",
            platform: "PC",
            releaseYear: 2011,
            copiesSold: 65000000,
            username: "user",
            public: false
        }
        fetch.mockResolvedValue({
            ok: true,
            json: async () => [game]
        });
        const onEdit = jest.fn();
        const onDelete = jest.fn();
        let renderer;
        await TestRenderer.act(async () => {
            renderer = TestRenderer.create(<CollectionCard collection={collection}
                                                            onEdit={onEdit}
                                                            onDelete={onDelete}/>);
        });
        const heading = renderer.root.findByType("h5");
        expect(heading.children).toContain("FavoriteRPGs");
        const showButton = renderer.root.findByType("button");
        await TestRenderer.act(async () => {
            await showButton.props.onClick();
        });
        expect(JSON.stringify(renderer.toJSON())).toContain("Skyrim");
    })
    test("owner can manage games inside their collection", async () => {
        const collection = {
            id: 1,
            name: "FavoriteRPGs",
            description: "My favorite RPG games",
            username: "user",
            public: true,
            createdAt: "2026-11-28T12:00:00"
        };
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
        const anotherGame = {
            id: 5,
            title: "Minecraft",
            genre: "Sandbox",
            platform: "PC",
            releaseYear: 2011,
            copiesSold: 300000000,
            username: "user",
            public: true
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
        fetch.mockResolvedValueOnce({
            ok: true,
            json: async () => [game]
        })
            .mockResolvedValue({
            ok: true,
            json: async () => [game, anotherGame]
        });
        const onEdit = jest.fn();
        const onDelete = jest.fn();
        let renderer;
        await TestRenderer.act(async () => {
            renderer = TestRenderer.create(<CollectionCard collection={collection}
                                                            onEdit={onEdit}
                                                            onDelete={onDelete}/>);
        });
        const heading = renderer.root.findByType("h5");
        expect(heading.children).toContain("FavoriteRPGs");
        const buttons = renderer.root.findAllByType("button");
        expect(buttons.length).toBe(3);
        buttons[0].props.onClick();
        buttons[1].props.onClick();
        expect(onEdit).toHaveBeenCalledWith(collection);
        expect(onDelete).toHaveBeenCalledWith(collection.id);
        await TestRenderer.act(async () => {
            await buttons[2].props.onClick();
        });
        expect(JSON.stringify(renderer.toJSON())).toContain("Skyrim");
        const dropdown = renderer.root.findByType("select");
        TestRenderer.act(() => {
            dropdown.props.onChange({
                target: { value: "5"}
            });
        });
        const expandButtons = renderer.root.findAllByType("button");
        expect(expandButtons.length).toBe(5);
        await TestRenderer.act(async () => {
            await expandButtons[4].props.onClick();
        });
        expect(fetch).toHaveBeenCalledWith(
            "/api/collections/1/games/5",
            expect.objectContaining({
                method: "POST"
            })
        );
        const updatedButtons = renderer.root.findAllByType("button");
        expect(updatedButtons.length).toBe(6)
        await TestRenderer.act(async () => {
            await updatedButtons[3].props.onClick();
        });
        expect(fetch).toHaveBeenCalledWith(
            "/api/collections/1/games/4",
            expect.objectContaining({
                method: "DELETE"
            })
        );
    })
    
    
})