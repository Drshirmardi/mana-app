package shared

import (
	"crypto/rand"
	"encoding/hex"
)

func RandomHex(bytesCount int) string {
	b := make([]byte, bytesCount)
	if _, err := rand.Read(b); err != nil {
		panic(err)
	}
	return hex.EncodeToString(b)
}
