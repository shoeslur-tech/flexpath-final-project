module.exports = {
    testEnvironment: "node",
    transform: {
        "^.+\\.[jt]sx?$" : "<rootDir>/jest.transform.cjs"
    },
    collectCoverageFrom: ["src/**/*.{js,jsx}"]
}