import React from "react";
import TestRenderer from "react-test-renderer";
import Games from "../pages/Games";

describe("Games", () => {
    beforeEach(() => {
        global.sessionStorage = {
            getItem: jest.fn(),
            setItem: jest.fn(),
            removeItem: jest.fn()
        };
        global.fetch = jest.fn();
    })
    test("loads and displays games", async () => {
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
        fetch.mockResolvedValue({
            ok: true,
            json: async () => [game]
        });
        let renderer;
        await TestRenderer.act(async () => {
            renderer = TestRenderer.create(<Games />);
        });
        const heading = renderer.root.findByType("h5");
        expect(heading.children).toContain("Skyrim");
        const forms = renderer.root.findAllByType("form");
        expect(forms.length).toBe(2);
        await TestRenderer.act(async () => {
            await forms[0].props.onSubmit({
                preventDefault: jest.fn()
            });
        });
        expect(fetch).toHaveBeenCalledTimes(2);
    })
    
})