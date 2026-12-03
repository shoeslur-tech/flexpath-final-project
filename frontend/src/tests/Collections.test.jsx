import React from "react";
import TestRenderer from "react-test-renderer";
import Collections from "../pages/Collections";

describe("Collections", () => {
    beforeEach(() => {
        global.sessionStorage = {
            getItem: jest.fn(),
            setItem: jest.fn(),
            removeItem: jest.fn()
        };
        global.fetch = jest.fn();
    })
    test("loads and displays collections", async () => {
        const collection = {
            id: 1,
            name: "FavoriteRPGs",
            description: "My favorite RPG games",
            username: "user",
            public: true,
            createdAt: "2026-11-28T12:00:00"
        };
        fetch.mockResolvedValue({
            ok: true,
            json: async () => [collection]
        });
        let renderer;
        await TestRenderer.act(async () => {
            renderer = TestRenderer.create(<Collections />);
        });
        const heading = renderer.root.findByType("h5");
        expect(heading.children).toContain("FavoriteRPGs");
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