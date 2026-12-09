import unittest

from fastapi.testclient import TestClient

from api.main import app


class SpamGuardApiTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.client = TestClient(app)

    def test_health_returns_ok(self) -> None:
        response = self.client.get("/api/sante")

        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.json(), {"statut": "ok"})

    def test_model_metrics_include_expected_fields(self) -> None:
        response = self.client.get("/api/modele")

        self.assertEqual(response.status_code, 200)
        self.assertEqual(
            set(response.json()),
            {
                "algorithme",
                "exactitude",
                "precision_spam",
                "rappel_spam",
                "f1_spam",
                "nb_entrainement",
                "nb_test",
                "date_entrainement",
            },
        )

    def test_analysis_classifies_spam_and_ham(self) -> None:
        spam = self.client.post(
            "/api/analyser",
            json={"texte": "Congratulations! You won a free iPhone. Click here to claim"},
        )
        ham = self.client.post("/api/analyser", json={"texte": "I'll call you when I get home"})

        self.assertEqual(spam.status_code, 200)
        self.assertEqual(spam.json()["label"], "spam")
        self.assertTrue(spam.json()["spam"])
        self.assertEqual(ham.status_code, 200)
        self.assertEqual(ham.json()["label"], "ham")
        self.assertFalse(ham.json()["spam"])

    def test_invalid_text_returns_readable_422(self) -> None:
        for payload in ({"texte": "   "}, {}, {"texte": "x" * 1001}):
            with self.subTest(payload=payload):
                response = self.client.post("/api/analyser", json=payload)

                self.assertEqual(response.status_code, 422)
                self.assertEqual(
                    response.json(),
                    {
                        "status": 422,
                        "message": "Le texte doit contenir entre 1 et 1000 caractères.",
                    },
                )


if __name__ == "__main__":
    unittest.main()
